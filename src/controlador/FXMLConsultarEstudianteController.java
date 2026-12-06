/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controlador;

import excepciones.DAOException;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.pojo.Estudiante;
import servicio.ServicioEstudiante;
import utilidades.Utilidades;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Clase controladora para la vista del CU-ConsutarEstudiante
 */
public class FXMLConsultarEstudianteController {

    @FXML
    private TextField campoMatriculaBusqueda;

    @FXML
    private Label etiquetaMatricula;

    @FXML
    private Label etiquetaNombre;

    @FXML
    private Label etiquetaApellidos;

    @FXML
    private Label etiquetaTutor;

    @FXML
    private Button botonActualizar;

    private ServicioEstudiante servicioEstudiante;
    private Estudiante estudianteConsultado;

    public void configurarServicio(ServicioEstudiante servicioEstudiante) {
        this.servicioEstudiante = servicioEstudiante;
    }

    @FXML
    private void initialize() {
        if (botonActualizar != null) {
            botonActualizar.setDisable(true);
        }
        limpiarResultadoConsulta();
    }

    @FXML
    private void consultarEstudiante() {
        try {
            Estudiante encontrado = servicioEstudiante.consultarEstudiantePorMatricula(campoMatriculaBusqueda.getText());
            if (encontrado != null) {
                estudianteConsultado = encontrado;
                mostrarDatosEstudiante(encontrado);
                botonActualizar.setDisable(false);
            } else {
                estudianteConsultado = null;
                limpiarResultadoConsulta();
                botonActualizar.setDisable(true);
                Utilidades.mostrarAlertaSimple(
                        "Sin resultados",
                        "No se encontró ningún estudiante con esa matrícula.",
                        Alert.AlertType.WARNING
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            Utilidades.mostrarAlertaSimple(
                    "Matrícula inválida",
                    excepcionValidacion.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error al consultar",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void abrirActualizarEstudiante() {
        if (estudianteConsultado == null) {
            Utilidades.mostrarAlertaSimple(
                    "Consulta requerida",
                    "Primero debes consultar un estudiante válido para poder actualizarlo.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        if (estudianteConsultado == null) {
        Utilidades.mostrarAlertaSimple(
                "Consulta requerida",
                "Primero debes consultar un estudiante válido para poder actualizarlo.",
                Alert.AlertType.WARNING
        );
        return;
    }

    try {
        FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("vista/FXMLActualizarEstudiante.fxml"));
        Parent raizVista = cargadorVista.load();

        FXMLActualizarEstudianteController controladorActualizacion = cargadorVista.getController();
        controladorActualizacion.configurarServicio(servicioEstudiante);
        controladorActualizacion.cargarEstudiante(estudianteConsultado);

        Stage escenarioActualizacion = new Stage();
        escenarioActualizacion.setTitle("Actualizar Estudiante");
        escenarioActualizacion.setScene(new Scene(raizVista));
        escenarioActualizacion.initModality(Modality.APPLICATION_MODAL);
        escenarioActualizacion.showAndWait();

    } catch (IOException excepcionCargaVista) {
        Utilidades.mostrarAlertaSimple(
                "Error de interfaz",
                "No se pudo abrir la ventana de actualización de estudiante.",
                Alert.AlertType.ERROR
        );
    }
    }

    private void mostrarDatosEstudiante(Estudiante estudiante) {
        etiquetaMatricula.setText(estudiante.getMatricula());
        etiquetaNombre.setText(estudiante.getNombre());
        etiquetaApellidos.setText(estudiante.getApellidos());
        etiquetaTutor.setText(
                estudiante.getIdTutor() != null ? String.valueOf(estudiante.getIdTutor()) : "Sin tutor asignado"
        );
    }

    private void limpiarResultadoConsulta() {
        etiquetaMatricula.setText("-");
        etiquetaNombre.setText("-");
        etiquetaApellidos.setText("-");
        etiquetaTutor.setText("-");
    }
}
    
