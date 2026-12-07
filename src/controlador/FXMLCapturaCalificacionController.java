package controlador;

import excepciones.DAOException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.pojo.Curso;
import modelo.pojo.Estudiante;
import modelo.pojo.Inscripcion;
import servicio.ServicioInscripcion;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la captura de calificación del CU-12 Asignar
 * calificaciones.
 */
public class FXMLCapturaCalificacionController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String[] NOMBRES_ANIO = {"1er Año", "2do Año",
        "3er Año", "4to Año"};

    @FXML
    private TextField txtEstudiante;
    @FXML
    private TextField txtMatricula;
    @FXML
    private TextField txtCurso;
    @FXML
    private ComboBox<Integer> cbAnioResidencia;
    @FXML
    private TextField txtCalificacion;

    private ServicioInscripcion servicioInscripcion;
    private Inscripcion inscripcion;
    private boolean calificacionGuardada;

    @FXML
    private void initialize() {
        cbAnioResidencia.setItems(FXCollections.observableArrayList(
                1, 2, 3, 4));
        cbAnioResidencia.setCellFactory(lista -> crearCeldaAnio());
        cbAnioResidencia.setButtonCell(crearCeldaAnio());
    }

    /**
     * Recibe los datos de la inscripción que se va a calificar.
     *
     * @param servicioInscripcion servicio con el que se guarda la calificación
     * @param inscripcion inscripción seleccionada, con su estudiante
     * @param curso curso al que pertenece la inscripción
     */
    public void cargarDatos(ServicioInscripcion servicioInscripcion,
            Inscripcion inscripcion, Curso curso) {
        this.servicioInscripcion = servicioInscripcion;
        this.inscripcion = inscripcion;
        Estudiante estudiante = inscripcion.getEstudiante();
        txtEstudiante.setText(estudiante.getNombre() + " "
                + estudiante.getApellidos());
        txtMatricula.setText(estudiante.getMatricula());
        txtCurso.setText(curso.getNombre());
    }

    /**
     * Indica si se registró la calificación antes de cerrar la ventana.
     *
     * @return true si la calificación quedó guardada
     */
    public boolean isCalificacionGuardada() {
        return calificacionGuardada;
    }

    @FXML
    private void guardarCalificacion() {
        try {
            inscripcion.setAnioResidencia(cbAnioResidencia.getValue());
            inscripcion.setCalificacion(leerCalificacion());
            if (servicioInscripcion.registrarCalificacion(inscripcion)) {
                calificacionGuardada = true;
                Utilidades.mostrarAlertaSimple("Confirmación",
                        "Calificación registrada exitosamente",
                        Alert.AlertType.INFORMATION);
                cerrarVentana();
            } else {
                // Otra persona pudo calificarlo mientras se capturaba
                Utilidades.mostrarAlertaSimple("Sin cambios",
                        "El estudiante ya tiene una calificación registrada "
                        + "en este curso", Alert.AlertType.WARNING);
                cerrarVentana();
            }
        } catch (IllegalArgumentException excepcion) {
            // FA-04 y FA-05
            inscripcion.setCalificacion(null);
            inscripcion.setAnioResidencia(null);
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    // FA-03: se cierra sin guardar
    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private Float leerCalificacion() {
        String texto = txtCalificacion.getText() == null
                ? "" : txtCalificacion.getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return Float.valueOf(texto);
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException("La calificación ingresada "
                    + "no es válida (debe estar entre 0 y 10)");
        }
    }

    private ListCell<Integer> crearCeldaAnio() {
        return new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer anio, boolean vacia) {
                super.updateItem(anio, vacia);
                setText(vacia || anio == null ? null : NOMBRES_ANIO[anio - 1]);
            }
        };
    }

    private void cerrarVentana() {
        ((Stage) txtCalificacion.getScene().getWindow()).close();
    }
}
