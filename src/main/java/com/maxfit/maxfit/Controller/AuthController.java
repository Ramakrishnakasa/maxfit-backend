package com.maxfit.maxfit.Controller;



import com.maxfit.maxfit.DTO.*;
import com.maxfit.maxfit.services.AuthService;
import com.maxfit.maxfit.services.ForgotPasswordService;
import com.maxfit.maxfit.services.loginService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * Exposes /api/auth endpoints for registration (and later login).
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final loginService loginService;
    private final ForgotPasswordService forgotPasswordService;

    public AuthController(AuthService authService, loginService loginService,ForgotPasswordService forgotPasswordService) {
        this.authService = authService;
        this.loginService = loginService;
        this.forgotPasswordService = forgotPasswordService;
    }
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        AuthResponse resp = authService.register(req);
        return ResponseEntity.status(201).body(resp);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest lreq) {
        LoginResponse lres = loginService.login(lreq);
        return ResponseEntity.ok(lres);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        forgotPasswordService.forgotPassword(request.getEmail());

        // 🔐 Always return same response
        return ResponseEntity.ok(
                "If the email exists, a reset link has been sent"
        );
    }

    // ===============================
    // RESET PASSWORD
    // ===============================
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        forgotPasswordService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok("Password reset successful");
    }
}

