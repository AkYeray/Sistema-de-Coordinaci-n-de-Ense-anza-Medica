package controlador;

import excepciones.DAOException;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import modelo.pojo.Area;
import modelo.pojo.Estudiante;
import servicio.ServicioArea;
import servicio.ServicioEstudiante;
import utilidades.Utilidades;

public class FXMLAsignarAreaController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

    @FXML
    private Label etiquetaMatriculaEstudiante;

    @FXML
    private Label etiquetaNombreCompletoEstudiante;

    @FXML
    private ComboBox<Area> selectorArea;

    private Estudiante estudianteSeleccionado;
    private ServicioEstudiante servicioEstudiante;
    private ServicioArea servicioArea;

    public void configurarDatos(
            Estudiante estudianteSeleccionado,
            ServicioEstudiante servicioEstudiante,
            ServicioArea servicioArea
    ) {
        this.estudianteSeleccionado = estudianteSeleccionado;
        this.servicioEstudiante = servicioEstudiante;
        this.servicioArea = servicioArea;

        configurarFormatoSelectorArea();
        cargarAreas();
        mostrarInformacionEstudiante();
    }

    private void mostrarInformacionEstudiante() {
        if (estudianteSeleccionado != null) {
            etiquetaMatriculaEstudiante.setText(estudianteSeleccionado.getMatricula());
            etiquetaNombreCompletoEstudiante.setText(
                    estudianteSeleccionado.getNombre() + " " + estudianteSeleccionado.getApellidos()
            );
            seleccionarAreaActual(estudianteSeleccionado.getIdArea());
        }
    }

    private void configurarFormatoSelectorArea() {
        selectorArea.setConverter(new StringConverter<Area>() {
            @Override
            public String toString(Area area) {
                return area == null ? "" : area.getIdArea() + " - " + area.getNombre();
            }

            @Override
            public Area fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarAreas() {
        try {
            selectorArea.setItems(FXCollections.observableArrayList(servicioArea.obtenerTodasLasAreas()));
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error de conexión",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    private void seleccionarAreaActual(Integer identificadorAreaActual) {
        if (identificadorAreaActual == null) {
            return;
        }
        for (Area areaDisponible : selectorArea.getItems()) {
            if (Objects.equals(areaDisponible.getIdArea(),
                    identificadorAreaActual)) {
                selectorArea.getSelectionModel().select(areaDisponible);
                break;
            }
        }
    }

    @FXML
    private void asignarArea() {
        Area areaSeleccionada = selectorArea.getValue();

        if (areaSeleccionada == null) {
            Utilidades.mostrarAlertaSimple(
                    "Selección requerida",
                    "Debes seleccionar un área.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        if (Objects.equals(areaSeleccionada.getIdArea(),
                estudianteSeleccionado.getIdArea())) {
            Utilidades.mostrarAlertaSimple(
                    "Sin modificación",
                    "El estudiante ya tiene asignada esta área.",
                    Alert.AlertType.INFORMATION
            );
            return;
        }

        try {
            boolean asignada = servicioEstudiante.asignarAreaAEstudiante(
                    estudianteSeleccionado.getMatricula(),
                    areaSeleccionada.getIdArea()
            );

            if (asignada) {
                Utilidades.mostrarAlertaSimple(
                        "Asignación exitosa",
                        "El área fue asignada al estudiante correctamente.",
                        Alert.AlertType.INFORMATION
                );
                cerrarVentana();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin cambios",
                        "No se encontró un estudiante con esa matrícula para actualizar.",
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
                    "Error de conexión",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    private void cerrarVentana() {
        Stage ventanaActual = (Stage) selectorArea.getScene().getWindow();
        ventanaActual.close();
    }
}
