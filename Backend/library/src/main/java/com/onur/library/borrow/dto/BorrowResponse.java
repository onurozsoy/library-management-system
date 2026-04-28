package com.onur.library.borrow.dto;

import java.time.LocalDate;

public record BorrowResponse(
        Long borrowId,
        Long bookId,
        String bookTitle,
        String barcode,
        LocalDate borrowedAt,
        LocalDate dueDate,
        String status
) {
}