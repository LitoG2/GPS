package com.briolab.model;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private String folio;
    private int patientId;
    private String status;
    private LocalDateTime createdAt;

    public Order() {}

    public Order(String folio, int patientId) {
        this.folio = folio;
        this.patientId = patientId;
        this.status = "Pendiente";
    }

    // Getters y Setters
    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}