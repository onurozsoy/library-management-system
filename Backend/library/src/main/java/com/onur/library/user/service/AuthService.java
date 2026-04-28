package com.onur.library.user.service;

import com.onur.library.borrow.repository.BorrowRepository;
import com.onur.library.exception.ConflictException;
import com.onur.library.exception.UnauthorizedException;
import com.onur.library.reservation.enums.ReservationStatus;
import com.onur.library.reservation.repository.ReservationRepository;
import com.onur.library.security.JwtService;
import com.onur.library.user.dto.LoginRequest;
import com.onur.library.user.dto.LoginResponse;
import com.onur.library.user.dto.RegisterRequest;
import com.onur.library.user.entity.AppUser;
import com.onur.library.user.enums.Role;
import com.onur.library.user.repository.AppUserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final BorrowRepository borrowRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, BorrowRepository borrowRepository, ReservationRepository reservationRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.borrowRepository = borrowRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void register(RegisterRequest request) {
        if (appUserRepository.findByUsername(request.username()).isPresent()) {
            throw new ConflictException("Username already exists.");
        }

        AppUser user = new AppUser();
        user.setName(request.name());
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.MEMBER);
        user.setBlocked(false);

        appUserRepository.save(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void registerAdmin(RegisterRequest request) {
        if (appUserRepository.findByUsername(request.username()).isPresent()) {
            throw new ConflictException("Username already exists.");
        }

        AppUser user = new AppUser();
        user.setName(request.name());
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ADMIN);
        user.setBlocked(false);

        appUserRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Invalid username or password.");
        }

        if (user.isBlocked()) {
            throw new UnauthorizedException("User is blocked.");
        }

        if (user.getDeletedAt() != null) {
            throw new UnauthorizedException("This user has been deleted.");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void blockUser(Long userId) {

        AppUser user = appUserRepository.findByIdForUpdate(userId).orElseThrow(() -> new RuntimeException("User not found"));

        isUserAbleToDeleteOrBlock(userId);

        user.setBlocked(true);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void unblockUser(Long userId) {

        AppUser user = appUserRepository.findByIdForUpdate(userId).orElseThrow(() -> new RuntimeException("User not found"));

        user.setBlocked(false);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(Long userId) {

        AppUser user = appUserRepository.findByIdForUpdate(userId).orElseThrow(() -> new RuntimeException("User not found"));

        isUserAbleToDeleteOrBlock(userId);

        user.setDeletedAt(LocalDateTime.now());
    }

    private void isUserAbleToDeleteOrBlock(Long userId) {
        boolean hasActiveBorrow =
                borrowRepository.existsByUserIdAndReturnedAtIsNull(userId);

        boolean hasReservation =
                reservationRepository.existsByUserIdAndStatusIn(
                        userId,
                        List.of(ReservationStatus.WAITING, ReservationStatus.READY_FOR_PICKUP)
                );

        if (hasActiveBorrow || hasReservation) {
            throw new RuntimeException("User has active borrow or reservation");
        }
    }

}