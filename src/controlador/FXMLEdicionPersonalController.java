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
 * Descripción: Controlador de la ventana de edición del CU-17 Modificar
 * personal.
 */
public class FXMLEdicionPersonalController {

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
    private Personal personal;
    private boolean personalActualizado;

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

    /**
     * Muestra los datos actuales del personal que se va a modificar.
     *
     * @param servicioPersonal servicio con el que se guardan los cambios
     * @param personal personal seleccionado en la búsqueda
     */
    public void cargarPersonal(ServicioPersonal servicioPersonal,
            Personal personal) {
        this.servicioPersonal = servicioPersonal;
        this.personal = personal;
        txtNombre.setText(personal.getNombre());
        txtApellidos.setText(personal.getApellidos());
        txtCorreo.setText(personal.getCorreo());
        // Un rol fuera del catálogo queda vacío para que se elija uno válido
        if (ServicioPersonal.ROLES.contains(personal.getRol())) {
            cbRol.setValue(personal.getRol());
        }
    }

    /**
     * Indica si se guardaron los cambios antes de cerrar la ventana.
     *
     * @return true si el personal quedó actualizado
     */
    public boolean isPersonalActualizado() {
        return personalActualizado;
    }

    @FXML
    private void actualizarPersonal() {
        if (!validarCampos()) {
            // FA-03
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    MENSAJE_DATOS_INVALIDOS, Alert.AlertType.WARNING);
            return;
        }
        // Se edita una copia para no alterar la fila de la búsqueda si falla
        Personal personalModificado = new Personal(personal.getIdPersonal(),
                txtNombre.getText(), txtApellidos.getText(),
                txtCorreo.getText(), cbRol.getValue(),
                personal.getEstatus());
        try {
            servicioPersonal.actualizarPersonal(personalModificado,
                    personal.getCorreo());
            personalActualizado = true;
            Utilidades.mostrarAlertaSimple("Confirmación",
                    "Personal actualizado exitosamente",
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
