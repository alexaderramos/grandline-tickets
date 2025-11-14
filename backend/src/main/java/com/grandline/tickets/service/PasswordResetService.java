package com.grandline.tickets.service;

import com.grandline.tickets.model.entity.PasswordResetToken;
import com.grandline.tickets.model.entity.User;
import com.grandline.tickets.repository.PasswordResetTokenRepository;
import com.grandline.tickets.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {
    
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    
    private static final int TOKEN_EXPIRY_HOURS = 1;
    
    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        
        if (user == null) {
            // Por seguridad, no revelamos si el email existe o no
            log.warn("Password reset requested for non-existent email: {}", email);
            return;
        }
        
        if (!Boolean.TRUE.equals(user.getActive())) {
            log.warn("Password reset requested for inactive user: {}", email);
            return;
        }
        
        // Eliminar tokens anteriores del usuario
        tokenRepository.deleteByUser(user);
        
        // Crear nuevo token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS))
                .build();
        
        tokenRepository.save(resetToken);
        
        // Enviar email
        emailService.sendPasswordResetEmail(user.getEmail(), token, user.getName());
        
        log.info("Password reset token generated for user: {}", email);
    }
    
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository
                .findByTokenAndUsedAtIsNull(token)
                .orElse(null);
        
        if (resetToken == null) {
            log.warn("Invalid password reset token: {}", token);
            return false;
        }
        
        if (resetToken.isExpired()) {
            log.warn("Expired password reset token: {}", token);
            return false;
        }
        
        // Actualizar contraseña
        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Marcar token como usado
        resetToken.setUsedAt(LocalDateTime.now());
        tokenRepository.save(resetToken);
        
        log.info("Password successfully reset for user: {}", user.getEmail());
        
        return true;
    }
    
    public boolean validateToken(String token) {
        return tokenRepository.findByTokenAndUsedAtIsNull(token)
                .map(t -> !t.isExpired())
                .orElse(false);
    }
    
    @Transactional
    public void cleanupExpiredTokens() {
        tokenRepository.deleteExpiredTokens(LocalDateTime.now());
        log.info("Expired password reset tokens cleaned up");
    }
}
