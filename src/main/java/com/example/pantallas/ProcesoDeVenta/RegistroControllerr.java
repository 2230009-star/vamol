package com.example.pantallas.ProcesoDeVenta;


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

    public class RegistroControllerr {

        @FXML private TextField txtNuevoUsuario;
        @FXML private PasswordField txtNuevaClave;
        @FXML private PasswordField txtConfirmarClave;

        @FXML
        private void guardarUsuario(ActionEvent event) {
            String user = txtNuevoUsuario.getText();
            String pass = txtNuevaClave.getText();
            String confirm = txtConfirmarClave.getText();

            if (user.isEmpty() || pass.isEmpty()) {
                mostrarAlerta("Error", "Todos los campos son obligatorios.");
            } else if (!pass.equals(confirm)) {
                mostrarAlerta("Error", "Las contraseñas no coinciden.");
            } else {
                // INSERT INTO Usuarios (nombre, clave) VALUES (?, ?)
                System.out.println("Usuario registrado: " + user);
                regresarLogin(event);
            }
        }

        @FXML
        private void regresarLogin(ActionEvent event) {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/com/example/pantallas/Login.fxml"));
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Inicio de Sesión - Reposteria Rosato");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void mostrarAlerta(String titulo, String mensaje) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(titulo);
            alert.setContentText(mensaje);
            alert.showAndWait();
        }
    }

