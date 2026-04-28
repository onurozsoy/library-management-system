package com.onur.library.book.repository;

import com.onur.library.book.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByNameIgnoreCase(String name); //kitap kaydederken aynı author var mı diye baktım
}