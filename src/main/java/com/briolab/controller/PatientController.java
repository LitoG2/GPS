package com.briolab.controller;

import com.briolab.dao.PatientDAO;
import com.briolab.model.Patient;
import java.util.List;

public class PatientController {
    private final PatientDAO patientDAO;

    public PatientController() {
        this.patientDAO = new PatientDAO();
    }

    public List<Patient> getAllPatients() {
        return patientDAO.getAllPatients();
    }

    public boolean addPatient(Patient patient) {
        // Aquí en el futuro agregaremos validaciones más estrictas
        if (patient.getFirstName().isEmpty() || patient.getLastName().isEmpty()) {
            return false;
        }
        return patientDAO.addPatient(patient);
    }
}