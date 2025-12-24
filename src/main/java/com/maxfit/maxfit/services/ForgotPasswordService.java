package com.maxfit.maxfit.services;

import com.maxfit.maxfit.Entity.PasswordResetToken;
import com.maxfit.maxfit.Entity.User;
import com.maxfit.maxfit.Repository.PasswordResetTokenRepository;
import com.maxfit.maxfit.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
public class ForgotPasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public ForgotPasswordService(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // ===============================
    // FORGOT PASSWORD
    // ===============================
    public void forgotPassword(String email) {

        Optional<User> userOpt = userRepository.findByEmail(email);

        // 🔐 Silent return (security)
        if (userOpt.isEmpty()) {
            return;
        }

        String token = generateSecureToken();

        String resetUrl =
                "http://localhost:5173/reset-password?token=" + token;

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(email);
        resetToken.setToken(token);
        resetToken.setUsed(false);
        resetToken.setCreatedAt(LocalDateTime.now());
        resetToken.setExpiryTime(LocalDateTime.now().plusMinutes(15));

        passwordResetTokenRepository.save(resetToken);

        // 📧 Send email
        String subject = "Reset Your MaxFit Password";
        String body =
                "Click the link below to reset your password:\n\n" +
                        resetUrl +
                        "\n\nThis link expires in 15 minutes.";

//        emailService.sendEmail(email, subject, body)
//        ;
        emailService.sendResetPasswordEmail(email, resetUrl);

    }

    // ===============================
    // RESET PASSWORD
    // ===============================
    public void resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("Token already used");
        }

        if (resetToken.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expired");
        }

        User user = userRepository.findByEmail(resetToken.getEmail())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
    }

    // ===============================
    // TOKEN GENERATOR
    // ===============================
    private String generateSecureToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
}
