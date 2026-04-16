package com.example.pantallas;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtClave;

    @FXML
    private void ingresar(ActionEvent event) {
        String usuario = txtUsuario.getText();
        String clave = txtClave.getText();

        if (usuario.isEmpty() || clave.isEmpty()) {
            mostrarAlerta("Campos Vacíos", "Por favor, completa todos los campos.");
        } else {
            // Lógica de validación con SQL Server aquí
            if (usuario.equals("admin") && clave.equals("1234")) {
                System.out.println("Acceso concedido.");
            } else {
                mostrarAlerta("Error", "Credenciales incorrectas.");
            }
        }
    }

    @FXML
    private void crearCuenta(ActionEvent event) {
        cambiarEscena(event, "/com/example/pantallas/Registro.fxml", "Registro de Usuario");
    }

    private void cambiarEscena(ActionEvent event, String fxml, String titulo) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar la pantalla: " + fxml);
            e.printStackTrace();
        }
    }

    @FXML
    private void olvideContrasenia(ActionEvent event) { // <-- Revisa que tenga el @FXML
        System.out.println("Navegando a la pantalla de Recuperación...");
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}