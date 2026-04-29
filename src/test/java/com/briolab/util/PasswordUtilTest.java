package com.briolab.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite de pruebas unitarias para la clase PasswordUtil.
 * Demuestra cómo escribir pruebas con JUnit 5.
 */
@DisplayName("Test de PasswordUtil")
class PasswordUtilTest {

    @Test
    @DisplayName("Debe encriptar una contraseña correctamente")
    void testHashPassword_ShouldHashCorrectly() {
        // Arrange
        String password = "MySecure@Pass123";

        // Act
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Assert
        assertNotNull(hashedPassword);
        assertNotEquals(password, hashedPassword);
        assertTrue(hashedPassword.startsWith("$2a$") || hashedPassword.startsWith("$2b$")); // BCrypt prefix
    }

    @Test
    @DisplayName("Debe lanzar excepción con contraseña nula")
    void testHashPassword_ShouldThrowExceptionWithNullPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            PasswordUtil.hashPassword(null);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción con contraseña vacía")
    void testHashPassword_ShouldThrowExceptionWithEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            PasswordUtil.hashPassword("");
        });
    }

    @Test
    @DisplayName("Debe verificar contraseña correcta")
    void testVerifyPassword_ShouldReturnTrueForCorrectPassword() {
        // Arrange
        String password = "MySecure@Pass123";
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Act
        boolean isValid = PasswordUtil.verifyPassword(password, hashedPassword);

        // Assert
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Debe rechazar contraseña incorrecta")
    void testVerifyPassword_ShouldReturnFalseForIncorrectPassword() {
        // Arrange
        String password = "MySecure@Pass123";
        String wrongPassword = "WrongPassword123";
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Act
        boolean isValid = PasswordUtil.verifyPassword(wrongPassword, hashedPassword);

        // Assert
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Debe rechazar contraseña nula en verificación")
    void testVerifyPassword_ShouldReturnFalseForNullPassword() {
        // Arrange
        String hashedPassword = PasswordUtil.hashPassword("MySecure@Pass123");

        // Act
        boolean isValid = PasswordUtil.verifyPassword(null, hashedPassword);

        // Assert
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Debe aceptar contraseña fuerte")
    void testIsStrongPassword_ShouldReturnTrueForStrongPassword() {
        // Arrange
        String strongPassword = "MySecure@Pass123";

        // Act
        boolean isStrong = PasswordUtil.isStrongPassword(strongPassword);

        // Assert
        assertTrue(isStrong);
    }

    @Test
    @DisplayName("Debe rechazar contraseña muy corta")
    void testIsStrongPassword_ShouldRejectShortPassword() {
        // Arrange
        String shortPassword = "Pass@1";

        // Act
        boolean isStrong = PasswordUtil.isStrongPassword(shortPassword);

        // Assert
        assertFalse(isStrong);
    }

    @Test
    @DisplayName("Debe rechazar contraseña sin mayúsculas")
    void testIsStrongPassword_ShouldRejectPasswordWithoutUppercase() {
        // Arrange
        String password = "mysecure@pass123";

        // Act
        boolean isStrong = PasswordUtil.isStrongPassword(password);

        // Assert
        assertFalse(isStrong);
    }

    @Test
    @DisplayName("Debe rechazar contraseña sin minúsculas")
    void testIsStrongPassword_ShouldRejectPasswordWithoutLowercase() {
        // Arrange
        String password = "MYSECURE@PASS123";

        // Act
        boolean isStrong = PasswordUtil.isStrongPassword(password);

        // Assert
        assertFalse(isStrong);
    }

    @Test
    @DisplayName("Debe rechazar contraseña sin números")
    void testIsStrongPassword_ShouldRejectPasswordWithoutNumbers() {
        // Arrange
        String password = "MySecure@Pass";

        // Act
        boolean isStrong = PasswordUtil.isStrongPassword(password);

        // Assert
        assertFalse(isStrong);
    }

    @Test
    @DisplayName("Debe rechazar contraseña sin caracteres especiales")
    void testIsStrongPassword_ShouldRejectPasswordWithoutSpecialChars() {
        // Arrange
        String password = "MySecurePass123";

        // Act
        boolean isStrong = PasswordUtil.isStrongPassword(password);

        // Assert
        assertFalse(isStrong);
    }

    @Test
    @DisplayName("Debe generar contraseña temporal")
    void testGenerateTemporaryPassword_ShouldGenerateValidPassword() {
        // Act
        String tempPassword = PasswordUtil.generateTemporaryPassword();

        // Assert
        assertNotNull(tempPassword);
        assertEquals(12, tempPassword.length());
        assertTrue(PasswordUtil.isStrongPassword(tempPassword));
    }

    @Test
    @DisplayName("Debe proporcionar retroalimentación para contraseña débil")
    void testGetPasswordFeedback_ShouldProvideCorrectFeedback() {
        // Arrange
        String weakPassword = "pass";

        // Act
        String feedback = PasswordUtil.getPasswordFeedback(weakPassword);

        // Assert
        assertNotNull(feedback);
        assertFalse(feedback.isEmpty());
        assertTrue(feedback.contains("Mínimo 8 caracteres"));
    }

    @Test
    @DisplayName("Debe confirmar contraseña fuerte sin retroalimentación")
    void testGetPasswordFeedback_ShouldConfirmStrongPassword() {
        // Arrange
        String strongPassword = "MySecure@Pass123";

        // Act
        String feedback = PasswordUtil.getPasswordFeedback(strongPassword);

        // Assert
        assertNotNull(feedback);
        assertTrue(feedback.contains("✓ Contraseña fuerte"));
    }
}
