package controlador;

import excepciones.DAOException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;
import modelo.pojo.Personal;
import servicio.ServicioPersonal;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la vista del CU-16 Registrar personal.
 */
public class FXMLRegistroPersonalController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Existen campos vacíos o con datos inválidos";
    private static final String ESTILO_CAMPO_ERROR =
            "-fx-border-color: #d32f2f; -fx-border-width: 1.5;";

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtCorreo;
    @FXML
    private ComboBox<String> cbRol;

    private ServicioPersonal servicioPersonal;

    /**
     * Recibe el servicio con el que se registra al personal.
     *
     * @param servicioPersonal servicio de personal
     */
    public void configurarServicio(ServicioPersonal servicioPersonal) {
        this.servicioPersonal = servicioPersonal;
    }

    @FXML
    private void initialize() {
        cbRol.setItems(FXCollections.observableArrayList(
                ServicioPersonal.ROLES));
        // Limitar la captura evita datos que la base de datos rechazaría
        limitarLongitud(txtNombre, ServicioPersonal.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtApellidos,
                ServicioPersonal.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtCorreo, ServicioPersonal.LONGITUD_MAXIMA_CORREO);
    }

    @FXML
    private void registrarPersonal() {
        if (!validarCampos()) {
            // FA-02
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    MENSAJE_DATOS_INVALIDOS, Alert.AlertType.WARNING);
            return;
        }
        Personal personal = new Personal(null, txtNombre.getText(),
                txtApellidos.getText(), txtCorreo.getText(),
                cbRol.getValue(), true);
        try {
            String contrasenaTemporal =
                    servicioPersonal.registrarPersonal(personal);
            // Sin servidor de correo, la contraseña se entrega en persona
            Utilidades.mostrarAlertaSimple("Confirmación",
                    "Personal registrado exitosamente\n\n"
                    + "Usuario: " + personal.getCorreo() + "\n"
                    + "Contraseña temporal: " + contrasenaTemporal,
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException excepcion) {
            // FA-02 y FA-03
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    // FA-01: se cierra sin registrar al personal
    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    // Marca cada campo con error para que el personal lo identifique
    private boolean validarCampos() {
        boolean nombreValido = marcarCampo(txtNombre,
                !estaVacio(txtNombre.getText()));
        boolean apellidosValidos = marcarCampo(txtApellidos,
                !estaVacio(txtApellidos.getText()));
        boolean correoValido = marcarCampo(txtCorreo,
                ServicioPersonal.esCorreoValido(
                        txtCorreo.getText().trim()));
        boolean rolValido = marcarCampo(cbRol, cbRol.getValue() != null);
        return nombreValido && apellidosValidos && correoValido && rolValido;
    }

    private boolean marcarCampo(Control campo, boolean valido) {
        campo.setStyle(valido ? "" : ESTILO_CAMPO_ERROR);
        return valido;
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void limitarLongitud(TextField campo, int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= longitudMaxima
                        ? cambio : null));
    }

    private void cerrarVentana() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }
}
