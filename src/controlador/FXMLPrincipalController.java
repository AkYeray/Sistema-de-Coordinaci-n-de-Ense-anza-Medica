package controlador;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import modelo.pojo.Autenticacion;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 01/12/2026
 * Descripción: Controlador de la pantalla principal.
 */
public class FXMLPrincipalController {

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblTipoUsuario;

    /**
     * Muestra los datos del usuario que inició sesión.
     *
     * @param autenticacion resultado de un inicio de sesión permitido
     */
    public void inicializarInformacion(Autenticacion autenticacion) {
        lblNombre.setText("Bienvenido(a) "
                + autenticacion.getNombreCompleto());
        lblTipoUsuario.setText("Tipo de usuario: "
                + autenticacion.getUsuario().getTipoUsuario());
    }

    @FXML
    private void cerrarSesion() {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(
                    "/vista/FXMLInicioSesion.fxml"));
            Stage escenario = (Stage) lblNombre.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Inicio de sesión");
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo cerrar la sesión.", Alert.AlertType.ERROR);
        }
    }
}
