package controlador;

import excepciones.DAOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import modelo.pojo.Horario;
import modelo.pojo.Inscripcion;
import servicio.ServicioInscripcion;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la vista del CU-19 Consultar cursos, donde el
 * estudiante revisa sus cursos, calificaciones y constancias.
 */
public class FXMLMisCursosController {

    private static final String MENSAJE_ERROR_CONSULTA =
            "No fue posible recuperar la información, intentar más tarde";
    private static final String OPCION_TODOS = "Todos";
    private static final String[] DIAS_SEMANA = {"Lunes", "Martes",
        "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private ComboBox<String> cbAnio;
    @FXML
    private ComboBox<String> cbEstado;
    @FXML
    private TableView<Inscripcion> tblCursos;
    @FXML
    private TableColumn<Inscripcion, String> colCurso;
    @FXML
    private TableColumn<Inscripcion, String> colEstado;
    @FXML
    private TableColumn<Inscripcion, String> colAnio;
    @FXML
    private TableColumn<Inscripcion, String> colCalificacion;
    @FXML
    private Label lblCalificacion;
    @FXML
    private Label lblConstancia;
    @FXML
    private Label lblCalendario;
    @FXML
    private Label lblAvisoConstancia;
    @FXML
    private Button btnDescargarConstancia;
    @FXML
    private Button btnSolicitarRevision;

    private ServicioInscripcion servicioInscripcion;
    private List<Inscripcion> inscripciones = new ArrayList<>();

    @FXML
    private void initialize() {
        colCurso.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getCurso().getNombre()));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(
                ServicioInscripcion.calcularEstado(celda.getValue())));
        colAnio.setCellValueFactory(celda -> new SimpleStringProperty(
                obtenerAnio(celda.getValue())));
        colCalificacion.setCellValueFactory(celda -> new SimpleStringProperty(
                formatearCalificacion(celda.getValue())));
        cbEstado.setItems(FXCollections.observableArrayList(OPCION_TODOS,
                ServicioInscripcion.ESTADO_INSCRITO,
                ServicioInscripcion.ESTADO_EN_PROCESO,
                ServicioInscripcion.ESTADO_CONCLUIDO));
        cbEstado.setValue(OPCION_TODOS);
        btnSolicitarRevision.setText("Solicitar revisión de calificación");
        lblAvisoConstancia.setText(
                "Disponible cuando se generen las constancias");
        tblCursos.setPlaceholder(new Label("No hay cursos que mostrar"));
        tblCursos.getSelectionModel().selectedItemProperty().addListener(
                (propiedad, anterior, actual) -> mostrarDetalle(actual));
    }

    /**
     * Recibe el servicio y carga los cursos del estudiante que inició
     * sesión.
     *
     * @param servicioInscripcion servicio de inscripciones
     * @param matricula matrícula del estudiante
     */
    public void cargarCursos(ServicioInscripcion servicioInscripcion,
            String matricula) {
        this.servicioInscripcion = servicioInscripcion;
        try {
            inscripciones = servicioInscripcion.consultarCursosDeEstudiante(
                    matricula);
            cargarAnios();
            aplicarFiltros();
            if (inscripciones.isEmpty()) {
                // FA-01; se muestra cuando la ventana ya está visible
                Platform.runLater(() -> Utilidades.mostrarAlertaSimple(
                        "Sin cursos", "No tiene cursos asignados. "
                        + "Contacte a administración.",
                        Alert.AlertType.INFORMATION));
            }
        } catch (DAOException excepcion) {
            // EX-01
            Platform.runLater(() -> Utilidades.mostrarAlertaSimple(
                    "Error de consulta", MENSAJE_ERROR_CONSULTA,
                    Alert.AlertType.ERROR));
        }
    }

    // Los filtros trabajan sobre la lista ya consultada
    @FXML
    private void aplicarFiltros() {
        String anio = cbAnio.getValue();
        String estado = cbEstado.getValue();
        List<Inscripcion> filtradas = new ArrayList<>();
        for (Inscripcion inscripcion : inscripciones) {
            boolean coincideAnio = anio == null || OPCION_TODOS.equals(anio)
                    || anio.equals(obtenerAnio(inscripcion));
            boolean coincideEstado = estado == null
                    || OPCION_TODOS.equals(estado) || estado.equals(
                            ServicioInscripcion.calcularEstado(inscripcion));
            if (coincideAnio && coincideEstado) {
                filtradas.add(inscripcion);
            }
        }
        tblCursos.setItems(FXCollections.observableArrayList(filtradas));
    }

    // FA-02: la solicitud queda guardada para que el personal la revise
    @FXML
    private void solicitarRevision() {
        Inscripcion inscripcion = tblCursos.getSelectionModel()
                .getSelectedItem();
        if (inscripcion == null) {
            return;
        }
        try {
            servicioInscripcion.solicitarRevisionCalificacion(inscripcion);
            mostrarDetalle(inscripcion);
            Utilidades.mostrarAlertaSimple("Confirmación",
                    "Solicitud de revisión enviada",
                    Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple("Aviso",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de consulta",
                    MENSAJE_ERROR_CONSULTA, Alert.AlertType.ERROR);
        }
    }

    private void cargarAnios() {
        // TreeSet ordena los años y quita los repetidos
        TreeSet<String> anios = new TreeSet<>();
        for (Inscripcion inscripcion : inscripciones) {
            anios.add(obtenerAnio(inscripcion));
        }
        List<String> opciones = new ArrayList<>();
        opciones.add(OPCION_TODOS);
        opciones.addAll(anios.descendingSet());
        cbAnio.setItems(FXCollections.observableArrayList(opciones));
        cbAnio.setValue(OPCION_TODOS);
    }

    private void mostrarDetalle(Inscripcion inscripcion) {
        if (inscripcion == null) {
            lblCalificacion.setText("Calificación: -");
            lblConstancia.setText("Constancia: -");
            lblCalendario.setText("Calendario: -");
            lblAvisoConstancia.setVisible(false);
            btnSolicitarRevision.setDisable(true);
            return;
        }
        lblCalificacion.setText("Calificación: "
                + formatearCalificacion(inscripcion)
                + (Boolean.TRUE.equals(inscripcion.getRevisionSolicitada())
                        ? " (revisión solicitada)" : ""));
        lblConstancia.setText("Constancia: "
                + describirConstancia(inscripcion.getConstanciaValidada()));
        lblCalendario.setText("Calendario: " + formatearHorario(
                inscripcion.getCurso().getHorario()));
        // La descarga se habilitará cuando exista el archivo de constancia
        boolean constanciaValidada = Boolean.TRUE.equals(
                inscripcion.getConstanciaValidada());
        btnDescargarConstancia.setDisable(true);
        lblAvisoConstancia.setVisible(constanciaValidada);
        btnSolicitarRevision.setDisable(inscripcion.getCalificacion() == null
                || Boolean.TRUE.equals(inscripcion.getRevisionSolicitada()));
    }

    private String describirConstancia(Boolean constanciaValidada) {
        if (constanciaValidada == null) {
            return "Sin constancia";
        }
        return constanciaValidada ? "Validada" : "Pendiente de validación";
    }

    private String obtenerAnio(Inscripcion inscripcion) {
        return String.valueOf(inscripcion.getFechaInicio().getYear());
    }

    private String formatearCalificacion(Inscripcion inscripcion) {
        return inscripcion.getCalificacion() == null ? "-"
                : String.format("%.2f", inscripcion.getCalificacion());
    }

    private String formatearHorario(Horario horario) {
        if (horario == null || horario.getDia() == null
                || horario.getEntrada() == null
                || horario.getSalida() == null) {
            return "Sin horario";
        }
        return DIAS_SEMANA[horario.getDia() - 1] + " "
                + horario.getEntrada().format(FORMATO_HORA) + " - "
                + horario.getSalida().format(FORMATO_HORA);
    }
}
