package com.onur.library.borrow.service;

import com.onur.library.book.entity.Book;
import com.onur.library.book.entity.BookCopy;
import com.onur.library.book.enums.BookCopyStatus;
import com.onur.library.book.repository.BookCopyRepository;
import com.onur.library.book.repository.BookRepository;
import com.onur.library.borrow.dto.BorrowResponse;
import com.onur.library.borrow.entity.Borrow;
import com.onur.library.borrow.repository.BorrowRepository;
import com.onur.library.exception.ConflictException;
import com.onur.library.exception.NotFoundException;
import com.onur.library.reservation.entity.Reservation;
import com.onur.library.reservation.enums.ReservationStatus;
import com.onur.library.reservation.repository.ReservationRepository;
import com.onur.library.user.entity.AppUser;
import com.onur.library.user.repository.AppUserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BorrowService {

    private static final int BORROW_DAYS = 14;
    private static final BigDecimal DAILY_PENALTY = new BigDecimal("5.00");

    private final AppUserRepository appUserRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BorrowRepository borrowRepository;
    private final ReservationRepository reservationRepository;

    public BorrowService(AppUserRepository appUserRepository, BookRepository bookRepository, BookCopyRepository bookCopyRepository, BorrowRepository borrowRepository, ReservationRepository reservationRepository) {
        this.appUserRepository = appUserRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.borrowRepository = borrowRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public BorrowResponse borrowBook(Long userId, Long bookId) {
        AppUser user = appUserRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found."));
        if (user.isBlocked()) {
            throw new ConflictException("Blocked user cannot borrow books.");
        }

        Book book = bookRepository.findActiveById(bookId).orElseThrow(() -> new NotFoundException("Book not found."));

        BookCopy selectedCopy;

        List<BookCopy> reservedForUser = bookCopyRepository.findReservedCopyForUser(bookId, userId, BookCopyStatus.RESERVED, PageRequest.of(0, 1));


        if (!reservedForUser.isEmpty()) {// reserve edilmiş varsa ilk onu alıyor.
            selectedCopy = reservedForUser.getFirst();

            Reservation readyReservation = reservationRepository.findByBookIdAndUserIdAndStatus(bookId, userId, ReservationStatus.READY_FOR_PICKUP).orElse(null);
            if (readyReservation != null) {
                readyReservation.setStatus(ReservationStatus.COMPLETED);
            }
        } else {
            List<BookCopy> availableCopies = bookCopyRepository.findTopByBookIdAndStatusForUpdate(bookId, BookCopyStatus.AVAILABLE, PageRequest.of(0, 1));

            if (availableCopies.isEmpty()) {
                throw new ConflictException("No available copy. You may create a reservation.");
            }
            selectedCopy = availableCopies.getFirst();
        }

        selectedCopy.setStatus(BookCopyStatus.BORROWED);
        selectedCopy.setReservedByUserId(null);

        Borrow borrow = new Borrow();
        borrow.setUser(user);
        borrow.setBookCopy(selectedCopy);
        borrow.setBorrowedAt(LocalDate.now());
        borrow.setDueDate(LocalDate.now().plusDays(BORROW_DAYS));
        borrow.setPenaltyAmount(BigDecimal.ZERO);

        Borrow saved = borrowRepository.save(borrow);

        return new BorrowResponse(
                saved.getId(),
                book.getId(),
                book.getTitle(),
                selectedCopy.getBarcode(),
                saved.getBorrowedAt(),
                saved.getDueDate(),
                "BORROWED"
        );
    }


    @Transactional
    public void returnBook(Long borrowId) {
        Borrow borrow = borrowRepository.findByIdAndReturnedAtIsNull(borrowId).orElseThrow(() -> new NotFoundException("Active borrow not found."));

        borrow.setReturnedAt(LocalDate.now());

        if (borrow.getReturnedAt().isAfter(borrow.getDueDate())) {
            long lateDays = ChronoUnit.DAYS.between(borrow.getDueDate(), borrow.getReturnedAt());
            borrow.setPenaltyAmount(DAILY_PENALTY.multiply(BigDecimal.valueOf(lateDays)));
        }

        BookCopy copy = borrow.getBookCopy();

        List<Reservation> reservationList = reservationRepository.findFirstForUpdate(
                copy.getBook().getId(),
                ReservationStatus.WAITING,
                PageRequest.of(0, 1)
        );

        if (!reservationList.isEmpty()) {
            copy.setStatus(BookCopyStatus.RESERVED);
            copy.setReservedByUserId(reservationList.getFirst().getUser().getId());
            reservationList.getFirst().setStatus(ReservationStatus.READY_FOR_PICKUP);
        } else {
            copy.setStatus(BookCopyStatus.AVAILABLE);
            copy.setReservedByUserId(null);
        }
    }

    @Transactional
    public List<BorrowResponse> getMyBorrows(Long userId) {
        return borrowRepository.findByUserIdAndReturnedAtIsNull(userId)
                .stream()
                .map(b -> new BorrowResponse(
                        b.getId(),
                        b.getBookCopy().getBook().getId(),
                        b.getBookCopy().getBook().getTitle(),
                        b.getBookCopy().getBarcode(),
                        b.getBorrowedAt(),
                        b.getDueDate(),
                        "BORROWED"
                ))
                .toList();
    }

    @Transactional
    public List<BorrowResponse> findByUserId(Long userId) {
        return borrowRepository.findByUserId(userId)
                .stream()
                .map(b -> new BorrowResponse(
                        b.getId(),
                        b.getBookCopy().getBook().getId(),
                        b.getBookCopy().getBook().getTitle(),
                        b.getBookCopy().getBarcode(),
                        b.getBorrowedAt(),
                        b.getDueDate(),
                        "BORROWED"
                ))
                .toList();
    }
}