package com.maxfit.maxfit.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ============================
    // 1️⃣ Plain text email (keep)
    // ============================
    public void sendEmail(String to, String subject, String body) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("kittukasa11@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    // =====================================
    // 2️⃣ HTML reset password email (NEW)
    // =====================================
    public void sendResetPasswordEmail(String to, String resetUrl) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("MaxFit <kittukasa11@gmail.com>");
            helper.setTo(to);
            helper.setSubject("Reset your MaxFit password");

            String html = """
                <div style="font-family:Arial,sans-serif;max-width:520px;margin:auto">
                  <h2 style="color:#ef4444">Reset your MaxFit password</h2>

                  <p>We received a request to reset your password.</p>

                  <a href="%s"
                     style="display:inline-block;padding:12px 20px;
                     background:#ef4444;color:#fff;text-decoration:none;
                     border-radius:6px;margin:16px 0">
                     Reset Password
                  </a>

                  <p style="font-size:14px;color:#555">
                    This link will expire in 15 minutes.
                  </p>

                  <hr />
                  <p style="font-size:12px;color:#999">
                    If you didn’t request this, you can ignore this email.
                  </p>
                </div>
                """.formatted(resetUrl);

            helper.setText(html, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send reset password email", e);
        }
    }
}
