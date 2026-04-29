package com.briolab.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase Singleton para manejar la conexión con la base de datos MySQL.
 * Proporciona una única instancia de conexión a toda la aplicación.
 */
public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static DatabaseConnection instance;
    private Connection connection;

    // Configuración de base de datos
    private static final String URL = "jdbc:mysql://localhost:3306/briolab";
    private static final String USER = "root";
    private static final String PASSWORD = "12345"; // CAMBIAR EN PRODUCCIÓN
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Constructor privado para prevenir instanciación directa.
     */
    private DatabaseConnection() {
        try {
            Class.forName(DRIVER);
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            logger.info("✅ Conexión a la base de datos establecida correctamente.");
        } catch (ClassNotFoundException e) {
            logger.error("❌ Driver de MySQL no encontrado: {}", e.getMessage());
            throw new RuntimeException("Driver de MySQL no cargado", e);
        } catch (SQLException e) {
            logger.error("❌ Error al conectar a la base de datos: {}", e.getMessage());
            throw new RuntimeException("No se pudo conectar a la base de datos", e);
        }
    }

    /**
     * Obtiene la instancia única de DatabaseConnection.
     * @return instancia de DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Obtiene la conexión actual a la base de datos.
     * @return Connection
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                logger.warn("Reconectando a la base de datos...");
                this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            logger.error("Error al verificar la conexión: {}", e.getMessage());
        }
        return connection;
    }

    /**
     * Cierra la conexión con la base de datos.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Conexión a la base de datos cerrada.");
            }
        } catch (SQLException e) {
            logger.error("Error al cerrar la conexión: {}", e.getMessage());
        }
    }
}
