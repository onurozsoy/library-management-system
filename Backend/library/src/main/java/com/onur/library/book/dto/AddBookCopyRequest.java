package com.onur.library.book.dto;

import jakarta.validation.constraints.NotBlank;

public record AddBookCopyRequest(@NotBlank String barcode) {
}