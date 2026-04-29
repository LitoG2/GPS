package com.briolab.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LaboratoristView {
    private final VBox view;

    public LaboratoristView() {
        this.view = new VBox(20);
        this.view.setPadding(new Insets(30));
        crearInterfaz();
    }

    private void crearInterfaz() {
        Label titulo = new Label("Captura de Resultados Médicos");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.web("#2c3e50"));

        HBox splitPane = new HBox(20);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        // --- PANEL IZQUIERDO: Órdenes Pendientes ---
        VBox panelPendientes = new VBox(10);
        panelPendientes.setPrefWidth(350);
        panelPendientes.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label lblPendientes = new Label("Órdenes Pendientes");
        lblPendientes.setFont(Font.font("System", FontWeight.BOLD, 18));

        TableView<String> tablaOrdenes = new TableView<>();
        TableColumn<String, String> colFolio = new TableColumn<>("Folio");
        TableColumn<String, String> colEstado = new TableColumn<>("Estado");
        tablaOrdenes.getColumns().addAll(colFolio, colEstado);

        // Placeholder visual para indicar a la base de datos
        tablaOrdenes.setPlaceholder(new Label("No hay órdenes pendientes en este momento."));
        VBox.setVgrow(tablaOrdenes, Priority.ALWAYS);

        panelPendientes.getChildren().addAll(lblPendientes, tablaOrdenes);

        // --- PANEL DERECHO: Captura Protegida ---
        VBox panelCaptura = new VBox(20);
        panelCaptura.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 30; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        HBox.setHgrow(panelCaptura, Priority.ALWAYS);

        Label lblCaptura = new Label("Formato de Resultados (Química Sanguínea)");
        lblCaptura.setFont(Font.font("System", FontWeight.BOLD, 18));

        // 1. Datos Generales (BLOQUEADOS / NO EDITABLES)
        GridPane gridDatos = new GridPane();
        gridDatos.setHgap(15); gridDatos.setVgap(15);

        TextField txtFolio = new TextField("BRL-2026-0001");
        txtFolio.setEditable(false); // Cumpliendo regla de negocio
        txtFolio.setStyle("-fx-background-color: #f1f3f5; -fx-text-fill: #495057;");

        TextField txtPaciente = new TextField("Juan Pérez");
        txtPaciente.setEditable(false); // Cumpliendo regla de negocio
        txtPaciente.setStyle("-fx-background-color: #f1f3f5; -fx-text-fill: #495057;");

        gridDatos.addRow(0, new Label("Folio de Orden:"), txtFolio, new Label("Paciente:"), txtPaciente);

        // 2. Resultados Médicos (EDITABLES)
        VBox cajaResultados = new VBox(15);
        cajaResultados.setPadding(new Insets(20));
        cajaResultados.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 8;");

        GridPane gridResultados = new GridPane();
        gridResultados.setHgap(20); gridResultados.setVgap(15);

        TextField txtGlucosa = new TextField(); txtGlucosa.setPromptText("mg/dL");
        TextField txtColesterol = new TextField(); txtColesterol.setPromptText("mg/dL");
        TextField txtTrigliceridos = new TextField(); txtTrigliceridos.setPromptText("mg/dL");

        gridResultados.addRow(0, new Label("Glucosa:"), txtGlucosa);
        gridResultados.addRow(1, new Label("Colesterol Total:"), txtColesterol);
        gridResultados.addRow(2, new Label("Triglicéridos:"), txtTrigliceridos);

        cajaResultados.getChildren().addAll(new Label("Llenar métricas obtenidas:"), gridResultados);

        // 3. Botón de Acción
        Button btnGuardar = new Button("Guardar Resultados y Finalizar Orden");
        btnGuardar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setCursor(javafx.scene.Cursor.HAND);

        panelCaptura.getChildren().addAll(lblCaptura, gridDatos, new Separator(), cajaResultados, btnGuardar);

        splitPane.getChildren().addAll(panelPendientes, panelCaptura);
        view.getChildren().addAll(titulo, splitPane);
    }

    public VBox getView() {
        return view;
    }
}