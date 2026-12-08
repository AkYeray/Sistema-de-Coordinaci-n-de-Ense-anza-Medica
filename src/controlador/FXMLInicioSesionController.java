package controlador;

import excepciones.DAOException;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.dao.UsuarioDAO;
import modelo.pojo.Autenticacion;
import servicio.ServicioAutenticacion;
import utilidades.Utilidades;

public class FXMLInicioSesionController {

    private static final String TIPO_ESTUDIANTE = "ESTUDIANTE";
    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

    private final ServicioAutenticacion servicioAutenticacion =
            new ServicioAutenticacion(new UsuarioDAO());

    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField pwdPassword;
    @FXML
    private Label lblErrorUsuario;
    @FXML
    private Label lblErrorPassword;

    @FXML
    private void iniciarSesion() {
        if (validarCampos()) {
            autenticarUsuario(txtUsuario.getText().trim(),
                    pwdPassword.getText());
        }
    }

    private boolean validarCampos() {
        boolean faltaUsuario = txtUsuario.getText().trim().isEmpty();
        boolean faltaPassword = pwdPassword.getText().isEmpty();
        lblErrorUsuario.setVisible(faltaUsuario);
        lblErrorPassword.setVisible(faltaPassword);
        return !faltaUsuario && !faltaPassword;
    }

    private void autenticarUsuario(String username, String password) {
        try {
            Autenticacion autenticacion = servicioAutenticacion
                    .verificarCredenciales(username, password);
            if (autenticacion.isAccesoPermitido()) {
                mostrarPantallaPrincipal(autenticacion);
            } else {
                Utilidades.mostrarAlertaSimple("Acceso denegado",
                        autenticacion.getMensaje(), Alert.AlertType.WARNING);
            }
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    private void mostrarPantallaPrincipal(Autenticacion autenticacion) {
        boolean esEstudiante = TIPO_ESTUDIANTE.equals(
                autenticacion.getUsuario().getTipoUsuario());
        String rutaVista = esEstudiante
                ? "/vista/FXMLMenuEstudiante.fxml"
                : "/vista/FXMLMenuPersonal.fxml";
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    rutaVista));
            Parent vista = cargador.load();
            if (esEstudiante) {
                FXMLMenuEstudianteController controlador =
                        cargador.getController();
                controlador.inicializarInformacion(autenticacion);
            } else {
                FXMLMenuPersonalController controlador =
                        cargador.getController();
                controlador.inicializarInformacion(autenticacion);
            }
            Stage escenario = (Stage) txtUsuario.getScene().getWindow();
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Coordinación de Enseñanza Médica");
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo cargar la pantalla principal.",
                    Alert.AlertType.ERROR);
        }
    }
}
