package com.briolab.dao;

import com.briolab.config.DatabaseConnection;
import com.briolab.model.User;
import com.briolab.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para la tabla 'users'.
 * Maneja todas las operaciones de base de datos relacionadas con usuarios.
 */
public class UserDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);
    private final DatabaseConnection dbConnection;

    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserta un nuevo usuario en la base de datos.
     * @param user Usuario a insertar
     * @return ID del usuario creado, o -1 si falla
     */
    public int addUser(User user) {
        String sql = "INSERT INTO users (username, password, email, role, is_active) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, PasswordUtil.hashPassword(user.getPassword())); // Encriptar contraseña
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getRole().name());
            stmt.setBoolean(5, user.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);
                    logger.info("Usuario '{}' creado exitosamente con ID: {}", user.getUsername(), userId);
                    return userId;
                }
            }
        } catch (SQLException e) {
            logger.error("Error al insertar usuario: {}", e.getMessage());
        }
        return -1;
    }

    /**
     * Obtiene un usuario por su ID.
     * @param id ID del usuario
     * @return Usuario encontrado, o null si no existe
     */
    public User getUserById(int id) {
        String sql = "SELECT id, username, email, role, is_active, created_at, updated_at FROM users WHERE id = ?";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            logger.error("Error al obtener usuario por ID: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene un usuario por su nombre de usuario.
     * @param username Nombre de usuario
     * @return Usuario encontrado, o null si no existe
     */
    public User getUserByUsername(String username) {
        String sql = "SELECT id, username, password, email, role, is_active, created_at, updated_at FROM users WHERE username = ?";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                user.setPassword(rs.getString("password")); // Incluir contraseña encriptada para validación
                return user;
            }
        } catch (SQLException e) {
            logger.error("Error al obtener usuario por nombre: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene todos los usuarios del sistema.
     * @return Lista de usuarios
     */
    public List<User> getAllUsers() {
        String sql = "SELECT id, username, email, role, is_active, created_at, updated_at FROM users WHERE is_active = true";
        List<User> users = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            logger.info("Se obtuvieron {} usuarios del sistema", users.size());
        } catch (SQLException e) {
            logger.error("Error al obtener todos los usuarios: {}", e.getMessage());
        }
        return users;
    }

    /**
     * Actualiza los datos de un usuario.
     * @param user Usuario con datos actualizados
     * @return true si se actualizó, false si falló
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET username = ?, email = ?, role = ?, is_active = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole().name());
            stmt.setBoolean(4, user.isActive());
            stmt.setInt(5, user.getId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Usuario '{}' actualizado exitosamente", user.getUsername());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error al actualizar usuario: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Actualiza la contraseña de un usuario.
     * @param userId ID del usuario
     * @param newPassword Nueva contraseña (será encriptada)
     * @return true si se actualizó, false si falló
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, PasswordUtil.hashPassword(newPassword));
            stmt.setInt(2, userId);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Contraseña del usuario ID {} actualizada", userId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error al actualizar contraseña: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Desactiva un usuario (no lo elimina, solo marca como inactivo).
     * @param userId ID del usuario
     * @return true si se desactivó, false si falló
     */
    public boolean deactivateUser(int userId) {
        String sql = "UPDATE users SET is_active = false, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Usuario ID {} desactivado", userId);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error al desactivar usuario: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Valida las credenciales de un usuario.
     * @param username Nombre de usuario
     * @param password Contraseña ingresada
     * @return Usuario si las credenciales son válidas, null si no
     */
    public User authenticate(String username, String password) {
        User user = getUserByUsername(username);
        
        if (user != null && PasswordUtil.verifyPassword(password, user.getPassword())) {
            logger.info("Autenticación exitosa para usuario: {}", username);
            return user;
        }
        
        logger.warn("Intento fallido de autenticación para usuario: {}", username);
        return null;
    }

    /**
     * Método auxiliar para mapear un ResultSet a un objeto User.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setRole(User.UserRole.valueOf(rs.getString("role")));
        user.setActive(rs.getBoolean("is_active"));
        
        if (rs.getTimestamp("created_at") != null) {
            user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        
        return user;
    }

    /**
     * Verifica si un nombre de usuario ya existe en la base de datos.
     * @param username Nombre a verificar
     * @return true si existe, false si no
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error al verificar existencia de usuario: {}", e.getMessage());
        }
        return false;
    }
}
