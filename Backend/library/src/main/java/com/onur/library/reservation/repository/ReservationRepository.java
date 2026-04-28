package com.onur.library.reservation.repository;

import com.onur.library.reservation.entity.Reservation;
import com.onur.library.reservation.enums.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select r from Reservation r
            where r.book.id = :bookId
              and r.status = :status
            order by r.createdAt asc
            """)
    List<Reservation> findFirstForUpdate(@Param("bookId") Long bookId, @Param("status") ReservationStatus status, Pageable pageable);

    Optional<Reservation> findFirstByBookIdAndStatusOrderByCreatedAtAsc(Long bookId, ReservationStatus status);

    Optional<Reservation> findByBookIdAndUserIdAndStatus(Long bookId, Long userId, ReservationStatus status);

    List<Reservation> findByBookIdOrderByCreatedAtAsc(Long bookId);

    boolean existsByBookIdAndStatusIn(Long bookId, List<ReservationStatus> statuses);

    boolean existsByUserIdAndStatusIn(Long userId, List<ReservationStatus> statuses);

}