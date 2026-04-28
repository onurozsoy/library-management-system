package com.onur.library.user;

import com.onur.library.user.dto.LoginRequest;
import com.onur.library.user.dto.LoginResponse;
import com.onur.library.user.dto.RegisterRequest;
import com.onur.library.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
    }

    @PostMapping("/register-admin")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerAdmin(@Valid @RequestBody RegisterRequest request) {
        authService.registerAdmin(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PatchMapping("/users/{id}/block")
    public void blockUser(@PathVariable Long id) {
        authService.blockUser(id);
    }

    @PatchMapping("/users/{id}/unblock")
    public void unblockUser(@PathVariable Long id) {
        authService.unblockUser(id);
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        authService.deleteUser(id);
    }

}