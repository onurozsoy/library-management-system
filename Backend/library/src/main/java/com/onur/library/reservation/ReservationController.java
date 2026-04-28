package com.onur.library.reservation;

import com.onur.library.reservation.service.ReservationService;
import com.onur.library.reservation.dto.ReservationResponse;
import com.onur.library.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Long createReservation(@PathVariable Long bookId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return reservationService.createReservation(userDetails.getId(), bookId);
    }

    @GetMapping("/book/{bookId}")
    public List<ReservationResponse> getReservationsForBook(@PathVariable Long bookId) {
        return reservationService.getReservationsForBook(bookId);
    }
}
