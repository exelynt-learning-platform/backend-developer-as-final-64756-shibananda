package com.shibananda.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;

import com.shibananda.dto.reservation.ReservationRequest;
import com.shibananda.dto.reservation.ReservationResponse;
import com.shibananda.entity.ReservationStatus;

public interface ReservationService {
	 ReservationResponse createReservation(
	            ReservationRequest request,
	            String username
	    );

	    ReservationResponse getReservationById(
	            Long id,
	            String username,
	            boolean isAdmin
	    );

	    Page<ReservationResponse> getReservations(
	            ReservationStatus status,
	            BigDecimal minPrice,
	            BigDecimal maxPrice,
	            int page,
	            int size,
	            String sortBy,
	            String sortDirection,
	            String username,
	            boolean isAdmin
	    );

	    ReservationResponse updateReservation(
	            Long id,
	            ReservationRequest request,
	            String username,
	            boolean isAdmin
	    );

	    void deleteReservation(
	            Long id,
	            String username,
	            boolean isAdmin
	    );
}
