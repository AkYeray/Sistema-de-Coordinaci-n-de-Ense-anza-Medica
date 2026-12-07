package controlador;

import excepciones.DAOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.pojo.Estudiante;
import servicio.ServicioEstudiante;
import utilidades.Utilidades;
import utilidades.ValidadorCampos;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Clase controladora para la vista del CU-ActualizarEstudiante
 */

public class FXMLActualizarEstudianteController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

    @FXML
    private TextField campoMatricula;

    @FXML
    private TextField campoNombre;

    @FXML
    private TextField campoApellidos;

    private ServicioEstudiante servicioEstudiante;
    // Datos cargados al abrir, para detectar si se modificó algún campo
    private Estudiante estudianteOriginal;

    public void configurarServicio(ServicioEstudiante servicioEstudiante) {
        this.servicioEstudiante = servicioEstudiante;
    }

    public void cargarEstudiante(Estudiante estudiante) {
        if (estudiante == null) {
            return;
        }
        estudianteOriginal = estudiante;
        campoMatricula.setText(estudiante.getMatricula());
        campoMatricula.setEditable(false);
        campoNombre.setText(estudiante.getNombre());
        campoApellidos.setText(estudiante.getApellidos());
        
    }

    @FXML
    private void guardarCambios() {
        Estudiante estudianteModificado = new Estudiante();
        estudianteModificado.setMatricula(campoMatricula.getText());
        estudianteModificado.setNombre(campoNombre.getText());
        estudianteModificado.setApellidos(campoApellidos.getText());

        if (!hayCambios()) {
            // FA-01
            Utilidades.mostrarAlertaSimple(
                    "Sin modificación",
                    "No se ha modificado algún campo",
                    Alert.AlertType.INFORMATION
            );
            return;
        }

        try {           
            boolean actualizado = servicioEstudiante.actualizarEstudiante(estudianteModificado);
            if (actualizado) {
                Utilidades.mostrarAlertaSimple(
                        "Actualización exitosa",
                        "Actualización exitosa",
                        Alert.AlertType.INFORMATION
                );
                cerrarVentana();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin cambios",
                        "No se encontró el estudiante o no hubo cambios aplicados.",
                        Alert.AlertType.WARNING
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            // FA-02: se agrega el detalle para saber qué campo corregir
            Utilidades.mostrarAlertaSimple(
                    "Campos no válidos",
                    ServicioEstudiante.MENSAJE_CAMPOS_NO_VALIDOS + "\n"
                            + excepcionValidacion.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            // EX-01
            Utilidades.mostrarAlertaSimple(
                    "Error al actualizar",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    private boolean hayCambios() {
        if (estudianteOriginal == null) {
            return true;
        }
        String nombre = ValidadorCampos.normalizarTexto(campoNombre.getText());
        String apellidos = ValidadorCampos.normalizarTexto(
                campoApellidos.getText());
        return !nombre.equals(estudianteOriginal.getNombre())
                || !apellidos.equals(estudianteOriginal.getApellidos());
    }

    @FXML
    private void cancelarActualizacion() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage escenarioActual = (Stage) campoMatricula.getScene().getWindow();
        escenarioActual.close();
    }
}
