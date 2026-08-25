package com.shibananda.exception;

public class ReservationNotFoundException extends RuntimeException {

	public ReservationNotFoundException(String message) {
		super(message);
	}
}
