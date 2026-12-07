/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import excepciones.DAOException;
import java.time.LocalDate;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;
import modelo.pojo.Curso;
import modelo.pojo.Estudiante;
import modelo.pojo.Inscripcion;
import servicio.ServicioCurso;
import servicio.ServicioEstudiante;
import servicio.ServicioInscripcion;
import utilidades.Utilidades;

public class FXMLAsignarCursoController {

    @FXML
    private ComboBox<Estudiante> selectorEstudiante;

    @FXML
    private ComboBox<Curso> selectorCurso;

    @FXML
    private DatePicker selectorFechaInicio;

    @FXML
    private DatePicker selectorFechaFin;

    private ServicioInscripcion servicioInscripcion;
    private ServicioEstudiante servicioEstudiante;
    private ServicioCurso servicioCurso;

    public void configurarServicios(
            ServicioInscripcion servicioInscripcion,
            ServicioEstudiante servicioEstudiante,
            ServicioCurso servicioCurso
    ) {
        this.servicioInscripcion = servicioInscripcion;
        this.servicioEstudiante = servicioEstudiante;
        this.servicioCurso = servicioCurso;
        configurarFormatosVisuales();
        cargarCatalogos();
    }

    private void configurarFormatosVisuales() {
        selectorEstudiante.setConverter(new StringConverter<Estudiante>() {
            @Override
            public String toString(Estudiante estudiante) {
                if (estudiante == null) {
                    return "";
                }
                return estudiante.getMatricula() + " - " + estudiante.getNombre() + " " + estudiante.getApellidos();
            }

            @Override
            public Estudiante fromString(String texto) {
                return null;
            }
        });

        selectorCurso.setConverter(new StringConverter<Curso>() {
            @Override
            public String toString(Curso curso) {
                if (curso == null) {
                    return "";
                }
                return curso.getNrc() + " - " + curso.getNombre();
            }

            @Override
            public Curso fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarCatalogos() {
        try {
            List<Estudiante> estudiantesRegistrados = servicioEstudiante.obtenerTodosLosEstudiantes();
            List<Curso> cursosRegistrados = servicioCurso.obtenerTodosLosCursos();

            selectorEstudiante.setItems(FXCollections.observableArrayList(estudiantesRegistrados));
            selectorCurso.setItems(FXCollections.observableArrayList(cursosRegistrados));
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error al cargar datos",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void asignarCurso() {
        Estudiante estudianteSeleccionado = selectorEstudiante.getValue();
        Curso cursoSeleccionado = selectorCurso.getValue();
        LocalDate fechaInicioSeleccionada = selectorFechaInicio.getValue();
        LocalDate fechaFinSeleccionada = selectorFechaFin.getValue();

        if (estudianteSeleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    "Selección requerida",
                    "Debes seleccionar un estudiante.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        if (cursoSeleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    "Selección requerida",
                    "Debes seleccionar un curso.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        try {
            Inscripcion nuevaInscripcion = new Inscripcion(
                    estudianteSeleccionado.getMatricula(),
                    cursoSeleccionado.getNrc(),
                    fechaInicioSeleccionada,
                    fechaFinSeleccionada
            );

            boolean asignado = servicioInscripcion.asignarCursoAEstudiante(nuevaInscripcion);
            if (asignado) {
                Utilidades.mostrarAlertaSimple(
                        "Asignación exitosa",
                        "El curso fue asignado al estudiante correctamente.",
                        Alert.AlertType.INFORMATION
                );
                selectorCurso.getSelectionModel().clearSelection();
                selectorFechaInicio.setValue(null);
                selectorFechaFin.setValue(null);
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin cambios",
                        "No fue posible registrar la asignación del curso.",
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
                    "Error de asignación",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
    }
}
