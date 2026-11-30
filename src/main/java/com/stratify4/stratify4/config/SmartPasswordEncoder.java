package com.stratify4.stratify4.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * SmartPasswordEncoder
 * Soporta de manera transparente contraseñas con hash BCrypt moderno
 * y también contraseñas heredadas en texto plano de bases de datos existentes,
 * codificando siempre las nuevas contraseñas con BCrypt.
 */
@Component
public class SmartPasswordEncoder implements PasswordEncoder {

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }

        String raw = rawPassword.toString();

        // 1. Si la contraseña almacenada tiene formato de hash BCrypt ($2a$, $2b$, $2y$)
        if (encodedPassword.startsWith("$2a$") || encodedPassword.startsWith("$2b$") || encodedPassword.startsWith("$2y$")) {
            try {
                if (bcrypt.matches(raw, encodedPassword)) {
                    return true;
                }
            } catch (Exception ignored) {}
        }

        // 2. Compatibilidad con contraseñas en texto plano de registros heredados en la BD
        return raw.equals(encodedPassword);
    }
}
