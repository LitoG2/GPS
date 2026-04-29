package com.briolab.util;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase de utilidad para manejar encriptación y validación de contraseñas.
 * Utiliza BCrypt para proporcionar seguridad criptográfica fuerte.
 */
public class PasswordUtil {
    private static final Logger logger = LoggerFactory.getLogger(PasswordUtil.class);
    
    /**
     * Costo computacional de BCrypt (entre 4 y 31).
     * Valores más altos = más seguro pero más lento.
     * 12 es un buen balance entre seguridad y rendimiento.
     */
    private static final int BCRYPT_COST = 12;

    /**
     * Encripta una contraseña en texto plano usando BCrypt.
     * @param password Contraseña a encriptar
     * @return Contraseña encriptada (hash)
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        
        try {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_COST));
            logger.debug("Contraseña encriptada exitosamente");
            return hash;
        } catch (Exception e) {
            logger.error("Error al encriptar contraseña: {}", e.getMessage());
            throw new RuntimeException("Error al encriptar contraseña", e);
        }
    }

    /**
     * Verifica si una contraseña en texto plano coincide con su hash BCrypt.
     * @param plainPassword Contraseña en texto plano
     * @param hashedPassword Hash almacenado en BD
     * @return true si coinciden, false si no
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || plainPassword.isEmpty() || hashedPassword == null) {
            logger.warn("Intento de verificación con parámetros nulos o vacíos");
            return false;
        }
        
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            logger.error("Hash inválido: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Valida si una contraseña cumple con los requisitos de fortaleza.
     * Requisitos:
     * - Mínimo 8 caracteres
     * - Al menos una mayúscula
     * - Al menos una minúscula
     * - Al menos un número
     * - Al menos un carácter especial (!@#$%^&*)
     *
     * @param password Contraseña a validar
     * @return true si es válida, false si no
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecialChar = password.matches(".*[!@#$%^&*()_+=\\-\\[\\]{};':\"\\\\|,.<>?].*");

        return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
    }

    /**
     * Proporciona retroalimentación sobre los requisitos incumplidos de una contraseña.
     * @param password Contraseña a analizar
     * @return Mensaje con los requisitos faltantes
     */
    public static String getPasswordFeedback(String password) {
        StringBuilder feedback = new StringBuilder();

        if (password == null || password.isEmpty()) {
            return "La contraseña no puede estar vacía";
        }

        if (password.length() < 8) {
            feedback.append("• Mínimo 8 caracteres\n");
        }
        if (!password.matches(".*[A-Z].*")) {
            feedback.append("• Al menos una letra mayúscula\n");
        }
        if (!password.matches(".*[a-z].*")) {
            feedback.append("• Al menos una letra minúscula\n");
        }
        if (!password.matches(".*\\d.*")) {
            feedback.append("• Al menos un número\n");
        }
        if (!password.matches(".*[!@#$%^&*()_+=\\-\\[\\]{};':\"\\\\|,.<>?].*")) {
            feedback.append("• Al menos un carácter especial (!@#$%^&*)\n");
        }

        if (feedback.length() == 0) {
            return "✓ Contraseña fuerte";
        }

        return feedback.toString();
    }

    /**
     * Genera una contraseña temporal aleatoria para recuperación de contraseña.
     * @return Contraseña temporal de 12 caracteres
     */
    /**
     * Genera una contraseña temporal aleatoria para recuperación de contraseña.
     * Garantiza el cumplimiento de las reglas de una contraseña fuerte.
     * @return Contraseña temporal de 12 caracteres
     */
    public static String generateTemporaryPassword() {
        String upperCase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialChars = "!@#$%^&*()_+=-[]{};':\"\\|,.<>?";
        String allChars = upperCase + lowerCase + digits + specialChars;

        java.security.SecureRandom random = new java.security.SecureRandom();
        StringBuilder temp = new StringBuilder();

        // 1. Garantizar los 4 requisitos mínimos
        temp.append(upperCase.charAt(random.nextInt(upperCase.length())));
        temp.append(lowerCase.charAt(random.nextInt(lowerCase.length())));
        temp.append(digits.charAt(random.nextInt(digits.length())));
        temp.append(specialChars.charAt(random.nextInt(specialChars.length())));

        // 2. Rellenar los 8 caracteres restantes hasta llegar a 12
        for (int i = 4; i < 12; i++) {
            temp.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // 3. Mezclar los caracteres para que no tengan un patrón predecible (ej. siempre mayúscula primero)
        for (int i = temp.length() - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            char c = temp.charAt(index);
            temp.setCharAt(index, temp.charAt(i));
            temp.setCharAt(i, c);
        }

        return temp.toString();
    }
}
