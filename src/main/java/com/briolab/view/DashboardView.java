package com.briolab.view;

import com.briolab.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Vista principal del sistema (Dashboard).
 * Implementa Control de Acceso Basado en Roles (RBAC) según el Documento Base[cite: 1].
 */
public class DashboardView {
    private final User currentUser;
    private BorderPane layout;

    public DashboardView(User user) {
        this.currentUser = user;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("BRIOLAB - Panel de " + currentUser.getRole().getDisplayName());

        layout = new BorderPane();
        // Fondo gris claro para resaltar las tarjetas blancas (profundidad visual)
        layout.setStyle("-fx-background-color: #f4f6f9;");

        // 1. Sidebar con lógica de seguridad por roles
        VBox sidebar = crearSidebar(stage);

        // 2. Área Central Inicial (Bienvenida)
        mostrarVistaBienvenida();

        layout.setLeft(sidebar);

        // Ajustamos el tamaño inicial a 1100x750 para que el diseño respire
        Scene scene = new Scene(layout, 1100, 750);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Construye el menú lateral filtrando las opciones según el rol del usuario[cite: 1].
     */
    private VBox crearSidebar(Stage currentStage) {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(30, 15, 30, 15));
        // Sombra lateral para dar profundidad
        sidebar.setStyle("-fx-background-color: #2c3e50; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 15, 0, 5, 0);");
        sidebar.setPrefWidth(260);

        Label lblLogo = new Label("🔬 BRIOLAB");
        lblLogo.setTextFill(Color.WHITE);
        lblLogo.setFont(Font.font("System", FontWeight.BOLD, 22));
        lblLogo.setPadding(new Insets(0, 0, 30, 10));

        VBox menuContent = new VBox(8);
        VBox.setVgrow(menuContent, Priority.ALWAYS);

        // --- FILTRADO DE MÓDULOS POR ROL [cite: 1, 20-33] ---

        // MÓDULOS DE RECEPCIÓN: Admin y Recepcionista [cite: 1, 21, 24]
        if (currentUser.getRole() == User.UserRole.ADMIN || currentUser.getRole() == User.UserRole.RECEPTIONIST) {
            Button btnPacientes = crearBotonMenu("👥 Gestión de Pacientes");
            btnPacientes.setOnAction(e -> {
                PatientView vistaPacientes = new PatientView();
                layout.setCenter(vistaPacientes.getView());
            });

            Button btnOrdenes = crearBotonMenu("📝 Órdenes y Cobros");
            btnOrdenes.setOnAction(e -> mostrarVistaGenerica("Órdenes y Cobros", "Registro de análisis y cálculo de precios"));

            menuContent.getChildren().addAll(btnPacientes, btnOrdenes);
        }

        // MÓDULOS DE LABORATORIO: Admin y Laboratorista [cite: 1, 21, 29]
        if (currentUser.getRole() == User.UserRole.ADMIN || currentUser.getRole() == User.UserRole.LABORATORIST) {
            Button btnResultados = crearBotonMenu("🔬 Captura de Resultados");
            btnResultados.setOnAction(e -> {
                LaboratoristView vistaLab = new LaboratoristView();
                layout.setCenter(vistaLab.getView());
            });
            menuContent.getChildren().add(btnResultados);
        }

        if (currentUser.getRole() == User.UserRole.ADMIN) {
            Button btnConfig = crearBotonMenu("⚙️ Configuración Usuarios");
            btnConfig.setOnAction(e -> {
                UserConfigView configView = new UserConfigView();
                layout.setCenter(configView.getView());
            });
            menuContent.getChildren().add(btnConfig);
        }


        // Botón de salida (Visible para todos)
        Button btnSalir = crearBotonMenu("🚪 Cerrar Sesión");
        btnSalir.setStyle(btnSalir.getStyle() + "-fx-border-color: #e74c3c; -fx-border-width: 0 0 0 4;"); // Marca roja sutil
        btnSalir.setOnAction(e -> {
            currentStage.close();
            new LoginView(new Stage()).getView();
            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(new LoginView(loginStage).getView(), 350, 450));
            loginStage.show();
        });

        sidebar.getChildren().addAll(lblLogo, menuContent, btnSalir);
        return sidebar;
    }

    private Button crearBotonMenu(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setCursor(javafx.scene.Cursor.HAND);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-alignment: CENTER_LEFT; -fx-font-size: 15px; -fx-padding: 12; -fx-background-radius: 8;");

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-alignment: CENTER_LEFT; -fx-font-size: 15px; -fx-padding: 12; -fx-background-radius: 8;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-alignment: CENTER_LEFT; -fx-font-size: 15px; -fx-padding: 12; -fx-background-radius: 8;"));
        return btn;
    }

    private void mostrarVistaBienvenida() {
        mostrarVistaGenerica("¡Hola, " + currentUser.getUsername() + "!",
                "Has accedido con privilegios de: " + currentUser.getRole().getDisplayName());
    }

    private void mostrarVistaGenerica(String titulo, String subtitulo) {
        VBox contenedor = new VBox();
        contenedor.setAlignment(Pos.CENTER);
        contenedor.setPadding(new Insets(40));

        // Tarjeta blanca con sombra (Elevación)
        VBox tarjeta = new VBox(20);
        tarjeta.setAlignment(Pos.CENTER);
        tarjeta.setMaxSize(650, 350);
        tarjeta.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 15; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 20, 0, 0, 8); " +
                "-fx-padding: 60;");

        Label lblT = new Label(titulo);
        lblT.setFont(Font.font("System", FontWeight.BOLD, 32));
        lblT.setTextFill(Color.web("#2c3e50"));

        Label lblS = new Label(subtitulo);
        lblS.setFont(new Font("System", 18));
        lblS.setTextFill(Color.GRAY);

        tarjeta.getChildren().addAll(lblT, lblS);
        contenedor.getChildren().add(tarjeta);
        layout.setCenter(contenedor);
    }
}