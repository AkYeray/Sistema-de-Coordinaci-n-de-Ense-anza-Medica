package controlador;

import excepciones.DAOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.stage.Stage;
import modelo.pojo.Guardia;
import servicio.ServicioGuardia;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la vista del CU-14 Registrar guardia.
 */
public class FXMLRegistroGuardiaController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String ESTILO_CAMPO_ERROR =
            "-fx-border-color: #d32f2f; -fx-border-width: 1.5;";

    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;

    private ServicioGuardia servicioGuardia;

    /**
     * Recibe el servicio con el que se registran las guardias.
     *
     * @param servicioGuardia servicio de guardias
     */
    public void configurarServicio(ServicioGuardia servicioGuardia) {
        this.servicioGuardia = servicioGuardia;
    }

    @FXML
    private void initialize() {
        // Limitar la captura evita datos que la base de datos rechazaría
        limitarLongitud(txtNombre, ServicioGuardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion,
                ServicioGuardia.LONGITUD_MAXIMA_DESCRIPCION);
    }

    @FXML
    private void registrarGuardia() {
        boolean nombreVacio = marcarSiVacio(txtNombre);
        boolean descripcionVacia = marcarSiVacio(txtDescripcion);
        try {
            if (nombreVacio || descripcionVacia) {
                // FA-02: se muestra el mismo mensaje que valida el servicio
                throw new IllegalArgumentException(
                        "Existen campos vacíos o con datos inválidos");
            }
            servicioGuardia.registrarGuardia(new Guardia(null,
                    txtNombre.getText(), txtDescripcion.getText()));
            Utilidades.mostrarAlertaSimple("Confirmación",
                    "Guardia registrada exitosamente",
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

    // FA-01: se cierra sin registrar la guardia
    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private boolean marcarSiVacio(TextInputControl campo) {
        boolean vacio = campo.getText() == null
                || campo.getText().trim().isEmpty();
        campo.setStyle(vacio ? ESTILO_CAMPO_ERROR : "");
        return vacio;
    }

    private void limitarLongitud(TextInputControl campo,
            int longitudMaxima) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= longitudMaxima
                        ? cambio : null));
    }

    private void cerrarVentana() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }
}
