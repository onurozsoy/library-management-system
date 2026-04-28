package com.onur.library.book.dto;

import com.onur.library.book.entity.Category;

import java.util.List;

public record BookResponse(
        Long id,
        String title,
        List<String> authors,
        Category category,
        long availableCopies
) {
}