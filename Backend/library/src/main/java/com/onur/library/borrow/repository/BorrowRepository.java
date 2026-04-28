package com.onur.library.borrow.repository;

import com.onur.library.borrow.entity.Borrow;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {

    @EntityGraph(attributePaths = {"bookCopy", "bookCopy.book"})
    Optional<Borrow> findByIdAndReturnedAtIsNull(Long borrowId);

    @EntityGraph(attributePaths = {"bookCopy", "bookCopy.book"})
    List<Borrow> findByUserIdAndReturnedAtIsNull(Long userId);

    boolean existsByBookCopyBookIdAndReturnedAtIsNull(Long bookId);

    boolean existsByUserIdAndReturnedAtIsNull(Long userId);

    List<Borrow> findByUserId(Long userId);
}