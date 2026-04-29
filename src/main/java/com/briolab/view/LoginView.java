package com.briolab.view;

import com.briolab.controller.AuthController;
import com.briolab.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class LoginView {
    private final VBox root;
    private final AuthController authController;

    public LoginView(Stage primaryStage) {
        this.authController = new AuthController();

        // 1. Fondo con degradado profesional (Azul oscuro a un tono más claro)
        root = new VBox();
        root.setAlignment(Pos.CENTER);
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2c3e50")),
                new Stop(1, Color.web("#34495e")));
        root.setBackground(new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY)));

        // 2. La "Tarjeta" de Login
        VBox card = new VBox(20);
        card.setMaxWidth(320);
        card.setPadding(new Insets(40, 30, 40, 30));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 15; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 20, 0, 0, 10);");

        // Logo o Título
        Label lblLogo = new Label("🔬 BRIOLAB");
        lblLogo.setFont(Font.font("System", FontWeight.BOLD, 28));
        lblLogo.setTextFill(Color.web("#2c3e50"));

        Label lblSubtitulo = new Label("Acceso al Sistema");
        lblSubtitulo.setTextFill(Color.GRAY);

        // Campos de texto estilizados
        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Usuario");
        estilizarCampo(txtUsername);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");
        estilizarCampo(txtPassword);

        // Botón de Inicio de Sesión
        Button btnLogin = new Button("INICIAR SESIÓN");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setCursor(javafx.scene.Cursor.HAND);
        btnLogin.setStyle("-fx-background-color: #3498db; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 12; " +
                "-fx-background-radius: 8;");

        // Efecto hover para el botón
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 8;"));

        Label lblMensaje = new Label();
        lblMensaje.setFont(Font.font(12));

        // Lógica de inicio de sesión
        btnLogin.setOnAction(e -> {
            String username = txtUsername.getText();
            String password = txtPassword.getText();

            User user = authController.login(username, password);
            if (user != null) {
                lblMensaje.setTextFill(Color.GREEN);
                lblMensaje.setText("✅ Acceso concedido");

                DashboardView dashboard = new DashboardView(user);
                dashboard.show();
                primaryStage.close();

                // 3. Cerrar la ventana actual (Login)
                Stage stageActual = (Stage) btnLogin.getScene().getWindow();
                stageActual.close();

            } else {
                lblMensaje.setTextFill(Color.RED);
                lblMensaje.setText("❌ Usuario o contraseña incorrectos");
            }
        });

        card.getChildren().addAll(lblLogo, lblSubtitulo, txtUsername, txtPassword, btnLogin, lblMensaje);
        root.getChildren().add(card);
    }

    private void estilizarCampo(Control campo) {
        campo.setStyle("-fx-background-color: #f8f9fa; " +
                "-fx-border-color: #dee2e6; " +
                "-fx-border-radius: 8; " +
                "-fx-background-radius: 8; " +
                "-fx-padding: 10;");

        campo.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                campo.setStyle("-fx-background-color: white; -fx-border-color: #3498db; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10;");
            } else {
                campo.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10;");
            }
        });
    }

    public VBox getView() {
        return root;
    }
}