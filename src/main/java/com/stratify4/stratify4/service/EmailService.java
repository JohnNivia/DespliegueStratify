package com.stratify4.stratify4.service;

import com.stratify4.stratify4.entity.Usuario;
import com.stratify4.stratify4.repository.UsuarioRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public record ResultadoRecuperacion(boolean exito, String mensaje, String enlace, String token, boolean enviadoSmtp) {}

    @Transactional
    public ResultadoRecuperacion enviarRecuperacionClave(String email) {
        if (email == null || email.isBlank()) {
            return new ResultadoRecuperacion(false, "Por favor ingresa un correo electrónico válido.", null, null, false);
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email.trim())
                .or(() -> usuarioRepository.findByEmail(email.trim()))
                .orElse(null);

        if (usuario == null) {
            log.warn("Solicitud de restablecimiento para correo no registrado: {}", email);
            return new ResultadoRecuperacion(false, "El correo " + email + " no se encuentra registrado en el sistema.", null, null, false);
        }

        // Generar token único con vigencia de 2 horas
        String token = UUID.randomUUID().toString();
        usuario.setTokenRecuperacion(token);
        usuario.setFechaExpiracionToken(LocalDateTime.now().plusHours(2));
        usuarioRepository.save(usuario);

        String enlace = baseUrl + "/restablecerClave?token=" + token;

        boolean enviadoSmtp = false;

        if (mailSender != null && mailUsername != null && !mailUsername.isBlank()) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setFrom(mailUsername, "Stratify Plataforma");
                helper.setTo(usuario.getEmail());
                helper.setSubject("Stratify - Restablecimiento de Contraseña");

                String html = """
                    <div style="font-family: 'Segoe UI', Arial, sans-serif; background-color: #0a0e17; color: #ffffff; padding: 30px; border-radius: 12px; max-width: 600px; margin: 0 auto; border: 1px solid #374151;">
                        <div style="text-align: center; margin-bottom: 25px;">
                            <h1 style="color: #f59e0b; margin: 0; font-size: 28px; letter-spacing: 2px;">STRATIFY</h1>
                            <p style="color: #94a3b8; font-size: 13px; margin-top: 5px;">Sistema Profesional de Gestión de Inventario</p>
                        </div>
                        <h2 style="color: #ffffff; font-size: 18px; margin-bottom: 15px;">Hola, %s %s</h2>
                        <p style="color: #cbd5e1; font-size: 14px; line-height: 1.6;">
                            Hemos recibido una solicitud para restablecer la contraseña de acceso a tu cuenta en <strong>Stratify</strong>.
                        </p>
                        <p style="color: #cbd5e1; font-size: 14px; line-height: 1.6;">
                            Haz clic en el siguiente botón para definir tu nueva contraseña de forma segura:
                        </p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #f59e0b; color: #000000; text-decoration: none; padding: 12px 30px; font-weight: bold; border-radius: 8px; display: inline-block; font-size: 15px; box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);">
                                Restablecer Mi Contraseña
                            </a>
                        </div>
                        <p style="color: #94a3b8; font-size: 12px; line-height: 1.5;">
                            Si el botón no funciona, copia y pega este enlace en tu navegador:<br>
                            <a href="%s" style="color: #38bdf8; word-break: break-all;">%s</a>
                        </p>
                        <p style="color: #f87171; font-size: 12px; margin-top: 20px;">
                            <i style="color: #f59e0b;">Nota de seguridad:</i> Este enlace tiene una validez de <strong>2 horas</strong>. Si no solicitaste este cambio, puedes ignorar este mensaje de forma segura.
                        </p>
                        <hr style="border: 0; border-top: 1px solid #374151; margin: 25px 0;">
                        <p style="color: #64748b; font-size: 11px; text-align: center; margin: 0;">
                            &copy; 2026 Stratify Inventory Management Platform. Todos los derechos reservados.
                        </p>
                    </div>
                """.formatted(usuario.getNombre(), usuario.getApellido(), enlace, enlace, enlace);

                helper.setText(html, true);
                mailSender.send(message);
                enviadoSmtp = true;
                log.info("Correo de recuperación enviado satisfactoriamente vía SMTP a {}", usuario.getEmail());
            } catch (Exception e) {
                log.error("Fallo al enviar correo SMTP a {}: {}", usuario.getEmail(), e.getMessage());
            }
        }

        log.info("================================================================================");
        log.info("RESTABLECIMIENTO DE CONTRASEÑA STRATIFY");
        log.info("Usuario: {} ({})", usuario.getEmail(), usuario.getNombre());
        log.info("Token: {}", token);
        log.info("Enlace de recuperación: {}", enlace);
        log.info("Enviado vía servidor SMTP: {}", enviadoSmtp ? "SÍ" : "NO (Simulado / Configurar credenciales SMTP)");
        log.info("================================================================================");

        String mensaje;
        if (enviadoSmtp) {
            mensaje = "¡Enlace de recuperación enviado exitosamente a " + usuario.getEmail() + "! Revisa tu bandeja de entrada o spam.";
        } else {
            mensaje = "Se generó el enlace de recuperación para " + usuario.getEmail() + ".";
        }

        return new ResultadoRecuperacion(true, mensaje, enlace, token, enviadoSmtp);
    }

    @Transactional
    public boolean actualizarPasswordConToken(String token, String nuevaPassword) {
        if (token == null || token.isBlank() || nuevaPassword == null || nuevaPassword.isBlank()) {
            throw new IllegalArgumentException("El token y la nueva contraseña son obligatorios.");
        }

        Usuario usuario = usuarioRepository.findAll().stream()
                .filter(u -> token.equals(u.getTokenRecuperacion()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El token de recuperación no es válido o ya fue utilizado."));

        if (usuario.getFechaExpiracionToken() != null && usuario.getFechaExpiracionToken().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El enlace de recuperación ha expirado. Por favor solicita uno nuevo.");
        }

        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuario.setTokenRecuperacion(null);
        usuario.setFechaExpiracionToken(null);
        usuarioRepository.save(usuario);

        log.info("Contraseña actualizada con éxito para el usuario: {}", usuario.getEmail());
        return true;
    }
}
