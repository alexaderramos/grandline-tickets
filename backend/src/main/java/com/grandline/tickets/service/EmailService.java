package com.grandline.tickets.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;
    
    @Async
    public void sendPasswordResetEmail(String to, String token, String userName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            String resetLink = frontendUrl + "/reset-password?token=" + token;
            
            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: 'Inter', Arial, sans-serif; background-color: #0f172a; color: #e2e8f0; }
                        .container { max-width: 600px; margin: 0 auto; padding: 40px 20px; }
                        .card { background-color: #1e293b; border-radius: 16px; padding: 32px; border: 1px solid #334155; }
                        .logo { text-align: center; margin-bottom: 24px; }
                        .logo-text { font-size: 24px; font-weight: bold; color: #06b6d4; }
                        h1 { color: #ffffff; margin-bottom: 16px; }
                        p { color: #94a3b8; line-height: 1.6; }
                        .button { display: inline-block; background-color: #06b6d4; color: #ffffff; padding: 14px 28px; border-radius: 8px; text-decoration: none; font-weight: 600; margin: 24px 0; }
                        .button:hover { background-color: #0891b2; }
                        .footer { text-align: center; margin-top: 32px; color: #64748b; font-size: 14px; }
                        .warning { background-color: #422006; border: 1px solid #854d0e; border-radius: 8px; padding: 16px; margin-top: 24px; }
                        .warning p { color: #fcd34d; margin: 0; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="card">
                            <div class="logo">
                                <span class="logo-text">🎫 Grand Line Tickets</span>
                            </div>
                            <h1>Recuperación de Contraseña</h1>
                            <p>Hola <strong>%s</strong>,</p>
                            <p>Recibimos una solicitud para restablecer la contraseña de tu cuenta. Haz clic en el siguiente botón para crear una nueva contraseña:</p>
                            <div style="text-align: center;">
                                <a href="%s" class="button">Restablecer Contraseña</a>
                            </div>
                            <div class="warning">
                                <p>⚠️ Este enlace expirará en 1 hora. Si no solicitaste este cambio, puedes ignorar este correo.</p>
                            </div>
                        </div>
                        <div class="footer">
                            <p>© 2025 Grand Line SAC - Sistema de Tickets</p>
                            <p>Este es un correo automático, no responder.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, resetLink);
            
            helper.setTo(to);
            helper.setSubject("🔐 Recuperación de Contraseña - Grand Line Tickets");
            helper.setText(htmlContent, true);
            helper.setFrom("noreply@grandline.pe");
            
            mailSender.send(message);
            log.info("Password reset email sent to: {}", to);
            
        } catch (MessagingException e) {
            log.error("Failed to send password reset email to: {}", to, e);
            // Fallback to simple text email
            sendSimplePasswordResetEmail(to, token, userName);
        }
    }
    
    private void sendSimplePasswordResetEmail(String to, String token, String userName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Recuperación de Contraseña - Grand Line Tickets");
            message.setText("""
                Hola %s,
                
                Recibimos una solicitud para restablecer tu contraseña.
                
                Usa el siguiente enlace para crear una nueva contraseña:
                %s/reset-password?token=%s
                
                Este enlace expirará en 1 hora.
                
                Si no solicitaste este cambio, puedes ignorar este correo.
                
                Saludos,
                Grand Line SAC
                """.formatted(userName, frontendUrl, token));
            message.setFrom("noreply@grandline.pe");
            
            mailSender.send(message);
            log.info("Simple password reset email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send simple password reset email to: {}", to, e);
        }
    }
}
