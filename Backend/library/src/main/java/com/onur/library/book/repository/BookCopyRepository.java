package com.onur.library.book.repository;

import com.onur.library.book.enums.BookCopyStatus;
import com.onur.library.book.entity.BookCopy;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    long countByBookIdAndStatus(Long bookId, BookCopyStatus status);

    long countByBookIdAndStatusAndReservedByUserId(Long bookId, BookCopyStatus status, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select bc from BookCopy bc
            where bc.book.id = :bookId
              and bc.status = :status
            order by bc.id asc
            """)
    List<BookCopy> findTopByBookIdAndStatusForUpdate(@Param("bookId") Long bookId, @Param("status") BookCopyStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select bc from BookCopy bc
            where bc.book.id = :bookId
              and bc.status = :status
              and bc.reservedByUserId = :userId
            order by bc.id asc
            """)
    List<BookCopy> findReservedCopyForUser(@Param("bookId") Long bookId, @Param("userId") Long userId, @Param("status") BookCopyStatus status, Pageable pageable);

}