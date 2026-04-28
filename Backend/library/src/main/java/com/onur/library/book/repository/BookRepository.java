package com.onur.library.book.repository;

import com.onur.library.book.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = {"authors", "category"})
    @Query("select b from Book b where b.deletedAt is null")
    List<Book> findAllActive(); // Bütün kitapları getir dediğimizde silinmişleri çıkardım.

    @EntityGraph(attributePaths = {"authors", "category"})
    @Query("select b from Book b where b.id = :id and b.deletedAt is null") // eğer delete edilmemişse aktiftir. Eğer silinmişse kopya kaydına izin vermedim.
    Optional<Book> findActiveById(@Param("id") Long id);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
       select b from Book b
       where b.id = :bookId
         and b.deletedAt is null
       """)
    Optional<Book> findActiveByIdForUpdate(@Param("bookId") Long bookId);
}