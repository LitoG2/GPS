package com.briolab.dao;

import com.briolab.config.DatabaseConnection;
import com.briolab.model.Order;
import java.sql.*;
import java.time.LocalDate;

public class OrderDAO {
    private final DatabaseConnection dbConnection;

    public OrderDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // Genera el siguiente folio basado en el año actual y el conteo de la BD
    public String generarSiguienteFolio() {
        String prefijo = "BRL-" + LocalDate.now().getYear() + "-";
        String sql = "SELECT COUNT(*) + 1 as siguiente FROM orders WHERE folio LIKE ?";

        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, prefijo + "%");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                // Formatea a 4 dígitos: BRL-2026-0001
                return prefijo + String.format("%04d", rs.getInt("siguiente"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prefijo + "0001";
    }

    public boolean crearOrden(Order orden) {
        String sql = "INSERT INTO orders (folio, patient_id) VALUES (?, ?)";
        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, orden.getFolio());
            stmt.setInt(2, orden.getPatientId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}