package com.praktica.praktica.service;

import com.praktica.praktica.model.Usuario;
import com.praktica.praktica.repository.UsuarioRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Recuperación verificada por enlace enviado al correo del titular. */
@Service
public class PasswordResetService {
    private final UsuarioRepository usuarios;
    private final JwtService jwt;
    private final PasswordEncoder encoder;
    private final ObjectProvider<JavaMailSender> mailProvider;

    @Value("${APP_FRONTEND_URL:http://localhost:4200}")
    private String frontendUrl;

    @Value("${SPRING_MAIL_USERNAME:}")
    private String fromAddress;

    public PasswordResetService(UsuarioRepository usuarios, JwtService jwt, PasswordEncoder encoder,
                                ObjectProvider<JavaMailSender> mailProvider) {
        this.usuarios = usuarios;
        this.jwt = jwt;
        this.encoder = encoder;
        this.mailProvider = mailProvider;
    }

    public void solicitarEnlace(String email) {
        JavaMailSender sender = mailProvider.getIfAvailable();
        if (sender == null || fromAddress.isBlank()) {
            throw new IllegalStateException("El correo de recuperación no está configurado en el servidor");
        }
        // Respuesta idéntica para correos registrados y no registrados.
        Usuario usuario = usuarios.findByEmail(email == null ? "" : email.trim());
        if (usuario == null) return;

        String token = jwt.generatePasswordResetToken(usuario);
        String enlace = frontendUrl.replaceAll("/+$", "") + "/login#reset_token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(fromAddress);
        mensaje.setTo(usuario.getEmail());
        mensaje.setSubject("Prakticá - Recuperación de contraseña");
        mensaje.setText("Para restablecer tu contraseña, utiliza este enlace (válido por 15 minutos):\n"
                + enlace + "\nSi no lo solicitaste, ignora este mensaje.");
        sender.send(mensaje);
    }

    @Transactional
    public void restablecer(String token, String nuevaContrasena) {
        if (nuevaContrasena == null || nuevaContrasena.length() < 12
                || nuevaContrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres y máximo 72 bytes UTF-8");
        }
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Se necesita un enlace de recuperación válido");
        }
        String email = jwt.passwordResetSubject(token);
        Usuario usuario = usuarios.findByEmail(email);
        if (usuario == null) {
            throw new IllegalArgumentException("Enlace de recuperación inválido o expirado");
        }
        jwt.verifyPasswordResetToken(token, usuario);
        usuario.setContrasena(encoder.encode(nuevaContrasena));
        usuarios.save(usuario);
    }
}
