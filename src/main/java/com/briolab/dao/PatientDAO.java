package com.briolab.dao;

import com.briolab.config.DatabaseConnection;
import com.briolab.model.Patient;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    private final DatabaseConnection dbConnection;

    public PatientDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // 1. Guardar un nuevo paciente
    public boolean addPatient(Patient patient) {
        String sql = "INSERT INTO patients (first_name, last_name, birth_date, gender, phone, email) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = dbConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, patient.getFirstName());
            stmt.setString(2, patient.getLastName());
            stmt.setDate(3, Date.valueOf(patient.getBirthDate()));
            stmt.setString(4, patient.getGender());
            stmt.setString(5, patient.getPhone());
            stmt.setString(6, patient.getEmail());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error al insertar paciente: " + e.getMessage());
            return false;
        }
    }

    // 2. Obtener la lista completa (Para la tabla de JavaFX)
    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY last_name ASC";

        try (Statement stmt = dbConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Patient p = new Patient();
                p.setId(rs.getInt("id"));
                p.setFirstName(rs.getString("first_name"));
                p.setLastName(rs.getString("last_name"));
                p.setBirthDate(rs.getDate("birth_date").toLocalDate());
                p.setGender(rs.getString("gender"));
                p.setPhone(rs.getString("phone"));
                p.setEmail(rs.getString("email"));

                patients.add(p);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al obtener pacientes: " + e.getMessage());
        }
        return patients;
    }
}