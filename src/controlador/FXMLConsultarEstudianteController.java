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
import servicio.ServicioArea;
import servicio.ServicioEstudiante;
import servicio.ServicioPersonal;
import utilidades.Utilidades;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Clase controladora para la vista del CU-ConsutarEstudiante
 */

public class FXMLConsultarEstudianteController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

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
    private Label etiquetaArea;

    @FXML
    private Button botonActualizar;

    @FXML
    private Button botonAsignarArea;

    @FXML
    private Button botonAsignarTutor;

    private ServicioEstudiante servicioEstudiante;
    private ServicioArea servicioArea;
    private ServicioPersonal servicioPersonal;
    private Estudiante estudianteConsultado;

    public void configurarServicio(ServicioEstudiante servicioEstudiante) {
        this.servicioEstudiante = servicioEstudiante;
    }

    public void configurarServicioArea(ServicioArea servicioArea) {
        this.servicioArea = servicioArea;
    }

    public void configurarServicios(ServicioEstudiante servicioEstudiante, ServicioArea servicioArea) {
        this.servicioEstudiante = servicioEstudiante;
        this.servicioArea = servicioArea;
    }

    public void configurarServicioPersonal(ServicioPersonal servicioPersonal) {
        this.servicioPersonal = servicioPersonal;
    }

    @FXML
    private void initialize() {
        establecerEstadoAcciones(false);
        limpiarResultadoConsulta();
    }

    @FXML
    private void consultarEstudiante() {
        try {
            Estudiante encontrado = servicioEstudiante.consultarEstudiantePorMatricula(campoMatriculaBusqueda.getText());
            if (encontrado != null) {
                estudianteConsultado = encontrado;
                mostrarDatosEstudiante(encontrado);
                establecerEstadoAcciones(true);
            } else {
                estudianteConsultado = null;
                limpiarResultadoConsulta();
                establecerEstadoAcciones(false);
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
            // EX-01
            Utilidades.mostrarAlertaSimple(
                    "Error al consultar",
                    MENSAJE_ERROR_CONEXION,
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

        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/vista/FXMLActualizarEstudiante.fxml"));
            Parent raizVista = cargadorVista.load();

            FXMLActualizarEstudianteController controladorActualizacion = cargadorVista.getController();
            controladorActualizacion.configurarServicio(servicioEstudiante);
            controladorActualizacion.cargarEstudiante(estudianteConsultado);

            Stage escenarioActualizacion = new Stage();
            escenarioActualizacion.setTitle("Actualizar Estudiante");
            escenarioActualizacion.setScene(new Scene(raizVista));
            escenarioActualizacion.initModality(Modality.APPLICATION_MODAL);
            escenarioActualizacion.showAndWait();

            refrescarEstudianteConsultado();

        } catch (IOException excepcionCargaVista) {
            Utilidades.mostrarAlertaSimple(
                    "Error de interfaz",
                    "No se pudo abrir la ventana de actualización de estudiante.",
                    Alert.AlertType.ERROR
            );
        } catch (DAOException excepcionAccesoDatos) {
            // EX-01
            Utilidades.mostrarAlertaSimple(
                    "Error al actualizar vista",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void abrirVentanaAsignarArea() {
        if (estudianteConsultado == null) {
            Utilidades.mostrarAlertaSimple(
                    "Sin estudiante seleccionado",
                    "Primero consulta un estudiante antes de asignarle un área.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        if (servicioArea == null) {
            Utilidades.mostrarAlertaSimple(
                    "Servicio no configurado",
                    "No se ha configurado el servicio de áreas para esta ventana.",
                    Alert.AlertType.ERROR
            );
            return;
        }

        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/vista/FXMLAsignarArea.fxml"));
            Parent raizVista = cargadorVista.load();

            FXMLAsignarAreaController controladorAsignarArea = cargadorVista.getController();
            controladorAsignarArea.configurarDatos(estudianteConsultado, servicioEstudiante, servicioArea);

            Stage ventanaModal = new Stage();
            ventanaModal.setTitle("Asignar Área a Estudiante");
            ventanaModal.initModality(Modality.APPLICATION_MODAL);
            ventanaModal.setScene(new Scene(raizVista));
            ventanaModal.showAndWait();

            refrescarEstudianteConsultado();

        } catch (IOException excepcionCargaVista) {
            Utilidades.mostrarAlertaSimple(
                    "Error de interfaz",
                    "No fue posible abrir la ventana de asignar área.",
                    Alert.AlertType.ERROR
            );
        } catch (DAOException excepcionAccesoDatos) {
            // EX-01
            Utilidades.mostrarAlertaSimple(
                    "Error al actualizar vista",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void abrirVentanaAsignarTutor() {
        if (estudianteConsultado == null || servicioPersonal == null) {
            return;
        }

        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/vista/FXMLAsignarTutor.fxml"));
            Parent raizVista = cargadorVista.load();

            FXMLAsignarTutorController controladorAsignarTutor = cargadorVista.getController();
            controladorAsignarTutor.configurarDatos(estudianteConsultado, servicioEstudiante, servicioPersonal);

            Stage ventanaModal = new Stage();
            ventanaModal.setTitle("Asignar Tutor a Estudiante");
            ventanaModal.initModality(Modality.APPLICATION_MODAL);
            ventanaModal.setScene(new Scene(raizVista));
            ventanaModal.showAndWait();

            refrescarEstudianteConsultado();
            establecerEstadoAcciones(estudianteConsultado != null);

        } catch (IOException excepcionCargaVista) {
            Utilidades.mostrarAlertaSimple(
                    "Error de interfaz",
                    "No fue posible abrir la ventana de asignar tutor.",
                    Alert.AlertType.ERROR
            );
        } catch (DAOException excepcionAccesoDatos) {
            // EX-01
            Utilidades.mostrarAlertaSimple(
                    "Error al actualizar vista",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    private void refrescarEstudianteConsultado() throws DAOException {
        if (estudianteConsultado != null) {
            estudianteConsultado = servicioEstudiante.consultarEstudiantePorMatricula(estudianteConsultado.getMatricula());
            if (estudianteConsultado != null) {
                mostrarDatosEstudiante(estudianteConsultado);
            }
        }
    }

    private void establecerEstadoAcciones(boolean habilitar) {
        if (botonActualizar != null) {
            botonActualizar.setDisable(!habilitar);
        }
        if (botonAsignarArea != null) {
            botonAsignarArea.setDisable(!habilitar);
        }
        // PrC-03 del CU-07: solo se asigna tutor a quien aún no lo tiene
        if (botonAsignarTutor != null) {
            boolean tieneTutor = estudianteConsultado != null
                    && estudianteConsultado.getIdTutor() != null;
            botonAsignarTutor.setDisable(!habilitar || tieneTutor);
        }
    }

    private void mostrarDatosEstudiante(Estudiante estudiante) {
        etiquetaMatricula.setText(estudiante.getMatricula());
        etiquetaNombre.setText(estudiante.getNombre());
        etiquetaApellidos.setText(estudiante.getApellidos());
        etiquetaTutor.setText(
                estudiante.getIdTutor() != null ? String.valueOf(estudiante.getIdTutor()) : "Sin tutor asignado"
        );
        if (etiquetaArea != null) {
            etiquetaArea.setText(
                    estudiante.getIdArea() != null
                            ? "Área #" + estudiante.getIdArea()
                            : "Sin área asignada"
            );
        }
    }

    private void limpiarResultadoConsulta() {
        etiquetaMatricula.setText("-");
        etiquetaNombre.setText("-");
        etiquetaApellidos.setText("-");
        etiquetaTutor.setText("-");
        if (etiquetaArea != null) {
            etiquetaArea.setText("-");
        }
    }
}
    
