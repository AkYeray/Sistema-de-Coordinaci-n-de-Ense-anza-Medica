package controlador;

import excepciones.DAOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.pojo.Estudiante;
import servicio.ServicioEstudiante;
import utilidades.Utilidades;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Clase controladora para la vista del CU-ActualizarEstudiante
 */

public class FXMLActualizarEstudianteController {

    @FXML
    private TextField campoMatricula;

    @FXML
    private TextField campoNombre;

    @FXML
    private TextField campoApellidos;

    private ServicioEstudiante servicioEstudiante;

    public void configurarServicio(ServicioEstudiante servicioEstudiante) {
        this.servicioEstudiante = servicioEstudiante;
    }

    public void cargarEstudiante(Estudiante estudiante) {
        if (estudiante == null) {
            return;
        }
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


        try {           
            boolean actualizado = servicioEstudiante.actualizarEstudiante(estudianteModificado);
            if (actualizado) {
                Utilidades.mostrarAlertaSimple(
                        "Actualización exitosa",
                        "Los datos del estudiante fueron actualizados correctamente.",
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
            Utilidades.mostrarAlertaSimple(
                    "Datos inválidos",
                    excepcionValidacion.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error al actualizar",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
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
