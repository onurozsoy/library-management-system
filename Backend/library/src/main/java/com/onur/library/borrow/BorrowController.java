package com.onur.library.borrow;

import com.onur.library.borrow.service.BorrowService;
import com.onur.library.borrow.dto.BorrowResponse;
import com.onur.library.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @PostMapping("/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowResponse borrowBook(@PathVariable Long bookId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        return borrowService.borrowBook(userDetails.getId(), bookId);
    }

    @PutMapping("/{borrowId}/return")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void returnBook(@PathVariable Long borrowId) {
        borrowService.returnBook(borrowId);
    }

    @GetMapping("/me")
    public List<BorrowResponse> getMyBorrows(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return borrowService.getMyBorrows(userDetails.getId());
    }

    @GetMapping("/{userId}/history")
    public List<BorrowResponse> findByUserId(@PathVariable Long userId) {
        return borrowService.findByUserId(userId);
    }


}