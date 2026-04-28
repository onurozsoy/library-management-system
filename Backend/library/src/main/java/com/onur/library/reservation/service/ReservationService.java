package com.onur.library.reservation.service;

import com.onur.library.book.entity.Book;
import com.onur.library.book.repository.BookCopyRepository;
import com.onur.library.book.enums.BookCopyStatus;
import com.onur.library.book.repository.BookRepository;
import com.onur.library.exception.ConflictException;
import com.onur.library.exception.NotFoundException;
import com.onur.library.reservation.enums.ReservationStatus;
import com.onur.library.reservation.entity.Reservation;
import com.onur.library.reservation.repository.ReservationRepository;
import com.onur.library.user.entity.AppUser;
import com.onur.library.user.repository.AppUserRepository;
import com.onur.library.reservation.dto.ReservationResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final AppUserRepository appUserRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;

    public ReservationService(ReservationRepository reservationRepository, AppUserRepository appUserRepository, BookRepository bookRepository, BookCopyRepository bookCopyRepository) {
        this.reservationRepository = reservationRepository;
        this.appUserRepository = appUserRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    @Transactional
    public Long createReservation(Long userId, Long bookId) {
        AppUser user = appUserRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found."));
        Book book = bookRepository.findActiveById(bookId).orElseThrow(() -> new NotFoundException("Book not found."));

        if (reservationRepository.findByBookIdAndUserIdAndStatus(bookId, userId, ReservationStatus.WAITING).isPresent()
                || reservationRepository.findByBookIdAndUserIdAndStatus(bookId, userId, ReservationStatus.READY_FOR_PICKUP).isPresent()) {
            throw new ConflictException("User already has an active reservation for this book.");
        }

        long availableCount = bookCopyRepository.countByBookIdAndStatus(bookId, BookCopyStatus.AVAILABLE);
        if (availableCount > 0) {
            throw new ConflictException("Book has available copies. Borrow directly instead of reserving.");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setStatus(ReservationStatus.WAITING);

        return reservationRepository.save(reservation).getId();
    }

    @Transactional
    public List<ReservationResponse> getReservationsForBook(Long bookId) { // kitaba göre rezervasyon sırası
        List<Reservation> reservations = reservationRepository.findByBookIdOrderByCreatedAtAsc(bookId);
        List<ReservationResponse> responses = new ArrayList<>();

        int position = 0;
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.WAITING || reservation.getStatus() == ReservationStatus.READY_FOR_PICKUP) {
                responses.add(new ReservationResponse(
                        reservation.getId(),
                        reservation.getUser().getId(),
                        reservation.getBook().getId(),
                        reservation.getStatus().name(),
                        position++
                ));
            }
        }

        return responses;
    }
}