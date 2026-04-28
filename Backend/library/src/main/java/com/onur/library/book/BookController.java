package com.onur.library.book;

import com.onur.library.book.service.BookService;
import com.onur.library.book.dto.*;
import com.onur.library.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Long createBook(@Valid @RequestBody BookCreateRequest request) {
        return bookService.createBook(request);
    }

    @PostMapping("/{bookId}/copies")//kopya yaratma
    @ResponseStatus(HttpStatus.CREATED)
    public void addCopy(@PathVariable Long bookId, @Valid @RequestBody AddBookCopyRequest request) {
        bookService.addCopy(bookId, request);
    }

    @DeleteMapping("/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long bookId) {
        bookService.deleteBook(bookId);
    }

    @GetMapping
    public List<BookResponse> getAllBooks(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return bookService.getAllBooks(userDetails.getId());
    }
}