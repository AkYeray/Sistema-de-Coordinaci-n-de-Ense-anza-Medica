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
import utilidades.ValidadorCampos;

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
        if (!hayCambios()) {
            Utilidades.mostrarAlertaSimple("Sin modificación",
                    "No se ha modificado algún campo",
                    Alert.AlertType.INFORMATION);
            return;
        }
        boolean nombreVacio = marcarSiVacio(txtNombre);
        boolean descripcionVacia = marcarSiVacio(txtDescripcion);
        if (nombreVacio || descripcionVacia) {
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    MENSAJE_DATOS_INVALIDOS, Alert.AlertType.WARNING);
            return;
        }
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

    private boolean hayCambios() {
        return !ValidadorCampos.normalizarTexto(txtNombre.getText()).equals(
                ValidadorCampos.normalizarTexto(guardia.getNombre()))
                || !ValidadorCampos.normalizarTexto(txtDescripcion.getText())
                        .equals(ValidadorCampos.normalizarTexto(
                                guardia.getDescripcion()));
    }

    private boolean marcarSiVacio(TextInputControl campo) {
        boolean vacio = ValidadorCampos.estaVacio(campo.getText());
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
