package com.briolab;

import com.briolab.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Instanciamos nuestra vista de Login
        LoginView loginView = new LoginView(primaryStage);

        // Creamos la escena y le damos un tamaño
        Scene scene = new Scene(loginView.getView(), 350, 400);

        primaryStage.setTitle("BRIOLAB - Acceso al Sistema");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        // launch() es el método de JavaFX que arranca la interfaz gráfica
        launch(args);
    }
}