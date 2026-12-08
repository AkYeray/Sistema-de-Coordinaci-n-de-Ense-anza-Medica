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
import utilidades.ValidadorCampos;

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

    public void configurarServicio(ServicioPersonal servicioPersonal) {
        this.servicioPersonal = servicioPersonal;
    }

    @FXML
    private void initialize() {
        cbRol.setItems(FXCollections.observableArrayList(
                ServicioPersonal.ROLES));
        limitarLongitud(txtNombre, ServicioPersonal.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtApellidos,
                ServicioPersonal.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtCorreo, ServicioPersonal.LONGITUD_MAXIMA_CORREO);
    }

    @FXML
    private void registrarPersonal() {
        if (!validarCampos()) {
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
            Utilidades.mostrarAlertaSimple("Confirmación",
                    "Personal registrado exitosamente\n\n"
                    + "Usuario: " + personal.getCorreo() + "\n"
                    + "Contraseña temporal: " + contrasenaTemporal,
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private boolean validarCampos() {
        boolean nombreValido = marcarCampo(txtNombre,
                ServicioPersonal.esNombreValido(
                        ValidadorCampos.normalizarTexto(txtNombre.getText())));
        boolean apellidosValidos = marcarCampo(txtApellidos,
                ServicioPersonal.esNombreValido(
                        ValidadorCampos.normalizarTexto(
                                txtApellidos.getText())));
        boolean correoValido = marcarCampo(txtCorreo,
                ServicioPersonal.esCorreoValido(
                        ValidadorCampos.normalizarTexto(
                                txtCorreo.getText())));
        boolean rolValido = marcarCampo(cbRol, cbRol.getValue() != null);
        return nombreValido && apellidosValidos && correoValido && rolValido;
    }

    private boolean marcarCampo(Control campo, boolean valido) {
        campo.setStyle(valido ? "" : ESTILO_CAMPO_ERROR);
        return valido;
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
