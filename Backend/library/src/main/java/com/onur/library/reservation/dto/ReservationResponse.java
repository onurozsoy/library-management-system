package com.onur.library.reservation.dto;

public record ReservationResponse(
        Long reservationId,
        Long userId,
        Long bookId,
        String status,
        int queuePosition
) {
}