package com.onur.library.book.service;

import com.onur.library.book.dto.AddBookCopyRequest;
import com.onur.library.book.dto.BookCreateRequest;
import com.onur.library.book.dto.BookResponse;
import com.onur.library.book.entity.Author;
import com.onur.library.book.entity.Book;
import com.onur.library.book.entity.BookCopy;
import com.onur.library.book.entity.Category;
import com.onur.library.book.enums.BookCopyStatus;
import com.onur.library.book.repository.AuthorRepository;
import com.onur.library.book.repository.BookCopyRepository;
import com.onur.library.book.repository.BookRepository;
import com.onur.library.book.repository.CategoryRepository;
import com.onur.library.borrow.repository.BorrowRepository;
import com.onur.library.exception.ConflictException;
import com.onur.library.exception.NotFoundException;
import com.onur.library.reservation.entity.Reservation;
import com.onur.library.reservation.enums.ReservationStatus;
import com.onur.library.reservation.repository.ReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowRepository borrowRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookCopyRepository bookCopyRepository;
    private final ReservationRepository reservationRepository;

    public BookService(BookRepository bookRepository, BorrowRepository borrowRepository, AuthorRepository authorRepository, CategoryRepository categoryRepository, BookCopyRepository bookCopyRepository, ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.borrowRepository = borrowRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
// security configte url bazlı değil service bazlı admin yetki kontrolü yaptım /books urlini kullanıcılarda kullanıyor.
    public Long createBook(BookCreateRequest request) {
        Book book = new Book();
        book.setTitle(request.title());

        request.authors().forEach(authorName -> {
            Author authors = authorRepository.findByNameIgnoreCase(authorName)
                    .orElseGet(() -> {
                        Author author = new Author();
                        author.setName(authorName);
                        return authorRepository.save(author);
                    });
            book.getAuthors().add(authors);
        });

        Category category = categoryRepository.findByNameIgnoreCase(request.categoryName())
                .orElseGet(() -> {
                    Category c = new Category();
                    c.setName(request.categoryName());
                    return categoryRepository.save(c);
                });

        book.setCategory(category);


        return bookRepository.save(book).getId();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void addCopy(Long bookId, AddBookCopyRequest request) {
        Book book = bookRepository.findActiveById(bookId).orElseThrow(() -> new NotFoundException("Book not found."));

        if (bookCopyRepository.findAll().stream().anyMatch(copy -> copy.getBarcode().equals(request.barcode()))) {
            throw new ConflictException("Barcode already exists.");
        }

        Reservation nextReservation = reservationRepository.findFirstByBookIdAndStatusOrderByCreatedAtAsc(bookId, ReservationStatus.WAITING).orElse(null);

        BookCopy copy = new BookCopy();
        copy.setBook(book);
        copy.setBarcode(request.barcode());
        copy.setStatus(BookCopyStatus.AVAILABLE);
        if (nextReservation != null) {
            copy.setStatus(BookCopyStatus.RESERVED);
            copy.setReservedByUserId(nextReservation.getUser().getId());
            nextReservation.setStatus(ReservationStatus.READY_FOR_PICKUP);
        }
        bookCopyRepository.save(copy);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteBook(Long bookId) {

        Book book = bookRepository.findActiveByIdForUpdate(bookId).orElseThrow(() -> new NotFoundException("Book not found."));

        boolean hasActiveBorrow = borrowRepository.existsByBookCopyBookIdAndReturnedAtIsNull(bookId);

        boolean hasActiveReservation = reservationRepository.existsByBookIdAndStatusIn(bookId, List.of(ReservationStatus.WAITING, ReservationStatus.READY_FOR_PICKUP));

        if (hasActiveBorrow || hasActiveReservation) {
            throw new ConflictException("Book cannot be deleted because it has active borrow or reservation.");
        }

        book.setDeletedAt(LocalDateTime.now());
    }

    @Transactional
    public List<BookResponse> getAllBooks(Long userId) {//silinmişler hariç, reserve edilmişler dahil
        return bookRepository.findAllActive().stream()
                .map(book -> toResponse(book, userId))
                .collect(Collectors.toList());
    }

    private BookResponse toResponse(Book book, Long userId) {
        long available = bookCopyRepository.countByBookIdAndStatus(book.getId(), BookCopyStatus.AVAILABLE);
        long reservedForMe = bookCopyRepository.countByBookIdAndStatusAndReservedByUserId(book.getId(), BookCopyStatus.RESERVED, userId);
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthors().stream().map(Author::getName).toList(),
                book.getCategory(),
                available + reservedForMe
        );
    }
}