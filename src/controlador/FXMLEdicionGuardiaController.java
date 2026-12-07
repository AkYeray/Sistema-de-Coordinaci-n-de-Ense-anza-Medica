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
 * Descripción: Controlador de la ventana de edición del CU-15 Modificar
 * guardia.
 */
public class FXMLEdicionGuardiaController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Existen campos vacíos o con datos inválidos";
    private static final String ESTILO_CAMPO_ERROR =
            "-fx-border-color: #d32f2f; -fx-border-width: 1.5;";

    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;

    private ServicioGuardia servicioGuardia;
    private Guardia guardia;
    private boolean guardiaActualizada;

    @FXML
    private void initialize() {
        // Limitar la captura evita datos que la base de datos rechazaría
        limitarLongitud(txtNombre, ServicioGuardia.LONGITUD_MAXIMA_NOMBRE);
        limitarLongitud(txtDescripcion,
                ServicioGuardia.LONGITUD_MAXIMA_DESCRIPCION);
    }

    /**
     * Muestra los datos actuales de la guardia que se va a modificar.
     *
     * @param servicioGuardia servicio con el que se guardan los cambios
     * @param guardia guardia seleccionada en la búsqueda
     */
    public void cargarGuardia(ServicioGuardia servicioGuardia,
            Guardia guardia) {
        this.servicioGuardia = servicioGuardia;
        this.guardia = guardia;
        txtNombre.setText(guardia.getNombre());
        txtDescripcion.setText(guardia.getDescripcion());
    }

    /**
     * Indica si se guardaron los cambios antes de cerrar la ventana.
     *
     * @return true si la guardia quedó actualizada
     */
    public boolean isGuardiaActualizada() {
        return guardiaActualizada;
    }

    @FXML
    private void actualizarGuardia() {
        boolean nombreVacio = marcarSiVacio(txtNombre);
        boolean descripcionVacia = marcarSiVacio(txtDescripcion);
        if (nombreVacio || descripcionVacia) {
            // FA-03
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    MENSAJE_DATOS_INVALIDOS, Alert.AlertType.WARNING);
            return;
        }
        // Se edita una copia para no alterar la fila de la búsqueda si falla
        Guardia guardiaModificada = new Guardia(guardia.getIdGuardia(),
                txtNombre.getText(), txtDescripcion.getText());
        try {
            servicioGuardia.actualizarGuardia(guardiaModificada);
            guardiaActualizada = true;
            Utilidades.mostrarAlertaSimple("Confirmación",
                    "Guardia actualizada exitosamente",
                    Alert.AlertType.INFORMATION);
            cerrarVentana();
        } catch (IllegalArgumentException excepcion) {
            // FA-03 y FA-04
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    // FA-02: se cierra sin guardar los cambios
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
