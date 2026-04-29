package com.briolab.view;

import com.briolab.controller.PatientController;
import com.briolab.model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.time.LocalDate;

public class PatientView {
    private final VBox view;
    private final PatientController controller;
    private TableView<Patient> table;
    private ObservableList<Patient> patientList;

    public PatientView() {
        this.controller = new PatientController();
        this.view = new VBox(20);
        this.view.setPadding(new Insets(30));
        crearInterfaz();
        cargarDatos();
    }

    private void crearInterfaz() {
        Label titulo = new Label("Gestión de Pacientes");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.web("#2c3e50"));

        HBox splitPane = new HBox(20);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // --- PANEL IZQUIERDO: FORMULARIO ---
        VBox formPanel = new VBox(15);
        formPanel.setPrefWidth(300);
        formPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label formTitulo = new Label("Nuevo Paciente");
        formTitulo.setFont(Font.font("System", FontWeight.BOLD, 18));

        TextField txtNombre = new TextField(); txtNombre.setPromptText("Nombre");
        TextField txtApellido = new TextField(); txtApellido.setPromptText("Apellido");
        DatePicker dpNacimiento = new DatePicker(); dpNacimiento.setPromptText("Fecha Nacimiento");
        dpNacimiento.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> cbGenero = new ComboBox<>();
        cbGenero.getItems().addAll("Masculino", "Femenino", "Otro");
        cbGenero.setPromptText("Género");
        cbGenero.setMaxWidth(Double.MAX_VALUE);

        TextField txtTelefono = new TextField(); txtTelefono.setPromptText("Teléfono");
        TextField txtEmail = new TextField(); txtEmail.setPromptText("Correo Electrónico");

        Button btnGuardar = new Button("Guardar Paciente");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        formPanel.getChildren().addAll(formTitulo, txtNombre, txtApellido, dpNacimiento, cbGenero, txtTelefono, txtEmail, btnGuardar);

        // --- PANEL DERECHO: TABLA ---
        VBox tablePanel = new VBox(10);
        tablePanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        HBox.setHgrow(tablePanel, Priority.ALWAYS);

        table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Patient, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Patient, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Patient, String> colApellido = new TableColumn<>("Apellido");
        colApellido.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<Patient, LocalDate> colFecha = new TableColumn<>("Nacimiento");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("birthDate"));

        table.getColumns().addAll(colId, colNombre, colApellido, colFecha);

        tablePanel.getChildren().add(table);

        // Acción del botón guardar
        btnGuardar.setOnAction(e -> {
            try {
                Patient p = new Patient(
                        txtNombre.getText(), txtApellido.getText(),
                        dpNacimiento.getValue(), cbGenero.getValue(),
                        txtTelefono.getText(), txtEmail.getText()
                );
                if(controller.addPatient(p)) {
                    cargarDatos(); // Recargar la tabla
                    // Limpiar campos
                    txtNombre.clear(); txtApellido.clear(); dpNacimiento.setValue(null);
                    cbGenero.setValue(null); txtTelefono.clear(); txtEmail.clear();
                }
            } catch (Exception ex) {
                System.out.println("Error al capturar datos: " + ex.getMessage());
            }
        });

        splitPane.getChildren().addAll(formPanel, tablePanel);
        view.getChildren().addAll(titulo, splitPane);
    }

    private void cargarDatos() {
        patientList = FXCollections.observableArrayList(controller.getAllPatients());
        table.setItems(patientList);
    }

    public VBox getView() {
        return view;
    }
}