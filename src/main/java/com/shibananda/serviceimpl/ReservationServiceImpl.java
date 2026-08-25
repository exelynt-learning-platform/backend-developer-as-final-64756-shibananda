package com.shibananda.serviceimpl;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shibananda.dto.reservation.ReservationRequest;
import com.shibananda.dto.reservation.ReservationResponse;
import com.shibananda.entity.Reservation;
import com.shibananda.entity.ReservationStatus;
import com.shibananda.entity.Resource;
import com.shibananda.entity.User;
import com.shibananda.exception.BadRequestException;
import com.shibananda.exception.ReservationNotFoundException;
import com.shibananda.exception.ResourceNotFoundException;
import com.shibananda.repository.ReservationRepository;
import com.shibananda.repository.ResourceRepository;
import com.shibananda.repository.UserRepository;
import com.shibananda.service.ReservationService;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;

    public ReservationServiceImpl(
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            ResourceRepository resourceRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
    }

    @Override
    public ReservationResponse createReservation(
            ReservationRequest request,
            String username
    ) {

        validateReservationTimes(
                request.getStartTime(),
                request.getEndTime()
        );

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Authenticated user not found"
                        )
                );

        Resource resource = resourceRepository.findById(
                request.getResourceId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Resource not found with id: "
                                + request.getResourceId()
                )
        );

        if (!resource.isAvailable()) {
            throw new BadRequestException(
                    "Resource is currently unavailable"
            );
        }

        Reservation reservation = new Reservation();

        reservation.setUser(user);
        reservation.setResource(resource);
        reservation.setPrice(request.getPrice());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());

        /*
         * USER-created reservations always start as PENDING.
         * The user cannot decide to create a CONFIRMED reservation.
         */
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation savedReservation =
                reservationRepository.save(reservation);

        return mapToResponse(savedReservation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(
            Long id,
            String username,
            boolean isAdmin
    ) {

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new ReservationNotFoundException(
                                        "Reservation not found with id: " + id
                                )
                        );

        if (!isAdmin &&
                !reservation.getUser().getUsername().equals(username)) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to access this reservation"
            );
        }

        return mapToResponse(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationResponse> getReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String sortDirection,
            String username,
            boolean isAdmin
    ) {

        validatePagination(page, size);

        validatePriceRange(minPrice, maxPrice);

        Pageable pageable = createPageable(
                page,
                size,
                sortBy,
                sortDirection
        );

        Page<Reservation> reservations;

        if (isAdmin) {

            reservations = reservationRepository.findAllWithFilters(
                    status,
                    minPrice,
                    maxPrice,
                    pageable
            );

        } else {

            User user = userRepository.findByUsername(username)
                    .orElseThrow(() ->
                            new BadRequestException(
                                    "Authenticated user not found"
                            )
                    );

            reservations = reservationRepository.findByUserWithFilters(
                    user.getId(),
                    status,
                    minPrice,
                    maxPrice,
                    pageable
            );
        }

        return reservations.map(this::mapToResponse);
    }

    @Override
    public ReservationResponse updateReservation(
            Long id,
            ReservationRequest request,
            String username,
            boolean isAdmin
    ) {

        if (!isAdmin) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only ADMIN can update reservations"
            );
        }

        validateReservationTimes(
                request.getStartTime(),
                request.getEndTime()
        );

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new ReservationNotFoundException(
                                        "Reservation not found with id: " + id
                                )
                        );

        Resource resource = resourceRepository.findById(
                request.getResourceId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Resource not found with id: "
                                + request.getResourceId()
                )
        );

        if (!resource.isAvailable()) {
            throw new BadRequestException(
                    "Resource is currently unavailable"
            );
        }

        ReservationStatus status =
                parseStatus(request.getStatus());

        reservation.setResource(resource);
        reservation.setPrice(request.getPrice());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setStatus(status);

        Reservation updatedReservation =
                reservationRepository.save(reservation);

        return mapToResponse(updatedReservation);
    }

    @Override
    public void deleteReservation(
            Long id,
            String username,
            boolean isAdmin
    ) {

        if (!isAdmin) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only ADMIN can delete reservations"
            );
        }

        Reservation reservation =
                reservationRepository.findById(id)
                        .orElseThrow(() ->
                                new ReservationNotFoundException(
                                        "Reservation not found with id: " + id
                                )
                        );

        reservationRepository.delete(reservation);
    }

    private ReservationStatus parseStatus(String status) {

        if (status == null || status.isBlank()) {
            throw new BadRequestException(
                    "Reservation status is required"
            );
        }

        try {

            return ReservationStatus.valueOf(
                    status.trim().toUpperCase()
            );

        } catch (IllegalArgumentException ex) {

            throw new BadRequestException(
                    "Invalid reservation status. Allowed values: "
                            + "PENDING, CONFIRMED, CANCELLED"
            );
        }
    }

    private void validateReservationTimes(
            java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime
    ) {

        if (startTime == null || endTime == null) {
            throw new BadRequestException(
                    "Start time and end time are required"
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new BadRequestException(
                    "End time must be after start time"
            );
        }
    }

    private void validatePriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {

        if (minPrice != null && minPrice.signum() < 0) {
            throw new BadRequestException(
                    "Minimum price cannot be negative"
            );
        }

        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new BadRequestException(
                    "Maximum price cannot be negative"
            );
        }

        if (minPrice != null &&
                maxPrice != null &&
                minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                    "Minimum price cannot be greater than maximum price"
            );
        }
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new BadRequestException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size < 1 || size > 100) {
            throw new BadRequestException(
                    "Size must be between 1 and 100"
            );
        }
    }

    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {

        if (sortBy == null || sortBy.isBlank()) {
            return PageRequest.of(page, size);
        }

        Sort.Direction direction;

        try {

            direction = Sort.Direction.fromString(
                    sortDirection == null
                            ? "asc"
                            : sortDirection
            );

        } catch (IllegalArgumentException ex) {

            throw new BadRequestException(
                    "Sort direction must be 'asc' or 'desc'"
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );
    }

    private ReservationResponse mapToResponse(
            Reservation reservation
    ) {

        return new ReservationResponse(
                reservation.getId(),
                reservation.getUser().getId(),
                reservation.getUser().getUsername(),
                reservation.getResource().getId(),
                reservation.getResource().getName(),
                reservation.getPrice(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getStatus()
        );
    }
}