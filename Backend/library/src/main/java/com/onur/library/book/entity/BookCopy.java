package com.onur.library.book.entity;

import com.onur.library.book.enums.BookCopyStatus;
import com.onur.library.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "book_copy")
public class BookCopy extends BaseEntity {

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(nullable = false, unique = true)
    private String barcode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookCopyStatus status;

    @Column(name = "reserved_by_user_id")
    private Long reservedByUserId;

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public BookCopyStatus getStatus() {
        return status;
    }

    public void setStatus(BookCopyStatus status) {
        this.status = status;
    }

    public Long getReservedByUserId() {
        return reservedByUserId;
    }

    public void setReservedByUserId(Long reservedByUserId) {
        this.reservedByUserId = reservedByUserId;
    }
}