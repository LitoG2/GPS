package com.briolab.view;

import com.briolab.controller.UserController;
import com.briolab.model.User;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class UserConfigView {
    private final VBox view;
    private final UserController controller;
    private TableView<User> table;

    public UserConfigView() {
        this.controller = new UserController();
        this.view = new VBox(20);
        this.view.setPadding(new Insets(30));
        crearInterfaz();
        actualizarTabla();
    }

    private void crearInterfaz() {
        Label titulo = new Label("Configuración de Usuarios y Personal");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.web("#2c3e50"));

        HBox contenido = new HBox(25);
        VBox.setVgrow(contenido, Priority.ALWAYS);

        // --- FORMULARIO DE REGISTRO ---
        VBox form = new VBox(15);
        form.setPrefWidth(320);
        form.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 25; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label lblForm = new Label("Registrar Nuevo Empleado");
        lblForm.setFont(Font.font("System", FontWeight.BOLD, 16));

        TextField txtUser = new TextField(); txtUser.setPromptText("Nombre de Usuario");
        PasswordField txtPass = new PasswordField(); txtPass.setPromptText("Contraseña");
        TextField txtEmail = new TextField(); txtEmail.setPromptText("Email");

        ComboBox<User.UserRole> cbRole = new ComboBox<>();
        cbRole.getItems().setAll(User.UserRole.values());
        cbRole.setPromptText("Asignar Rol");
        cbRole.setMaxWidth(Double.MAX_VALUE);

        Button btnAdd = new Button("CREAR CUENTA");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10;");

        form.getChildren().addAll(lblForm, txtUser, txtPass, txtEmail, cbRole, btnAdd);

        // --- TABLA DE PERSONAL ---
        VBox tableContainer = new VBox(10);
        tableContainer.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        HBox.setHgrow(tableContainer, Priority.ALWAYS);

        table = new TableView<>();
        TableColumn<User, String> colUser = new TableColumn<>("Usuario");
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<User, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<User, User.UserRole> colRole = new TableColumn<>("Rol");
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        table.getColumns().addAll(colUser, colEmail, colRole);
        tableContainer.getChildren().add(table);

        // Lógica del botón
        // Lógica del botón con validación de campos
        btnAdd.setOnAction(e -> {
            // 1. Verificar que ningún campo esté vacío y que se haya seleccionado un rol
            if (txtUser.getText().trim().isEmpty() ||
                    txtPass.getText().trim().isEmpty() ||
                    txtEmail.getText().trim().isEmpty() ||
                    cbRole.getValue() == null) {

                Alert alert = new Alert(Alert.AlertType.WARNING, "Por favor, completa todos los campos y selecciona un Rol.");
                alert.setTitle("Campos Incompletos");
                alert.show();
                return; // Detenemos la ejecución aquí para no provocar el error
            }

            // 2. Si todo está bien, intentamos registrar
            if (controller.registerUser(txtUser.getText(), txtPass.getText(), txtEmail.getText(), cbRole.getValue())) {
                actualizarTabla(); // Recargamos la tabla visual

                // Limpiamos los campos para el siguiente registro
                txtUser.clear();
                txtPass.clear();
                txtEmail.clear();
                cbRole.setValue(null);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Usuario creado exitosamente.");
                alert.setTitle("Éxito");
                alert.show();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "El nombre de usuario o email ya existe en la base de datos.");
                alert.setTitle("Error de Registro");
                alert.show();
            }
        });

        contenido.getChildren().addAll(form, tableContainer);
        view.getChildren().addAll(titulo, contenido);
    }

    private void actualizarTabla() {
        table.setItems(FXCollections.observableArrayList(controller.getAllUsers()));
    }

    public VBox getView() { return view; }
}