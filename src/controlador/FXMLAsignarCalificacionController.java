package controlador;

import excepciones.DAOException;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.pojo.Curso;
import modelo.pojo.Horario;
import modelo.pojo.Inscripcion;
import servicio.ServicioCurso;
import servicio.ServicioInscripcion;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la vista del CU-12 Asignar calificaciones.
 */
public class FXMLAsignarCalificacionController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String[] DIAS_SEMANA = {"Lunes", "Martes",
        "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private VBox vbxCursos;
    @FXML
    private TextField txtNombreCurso;
    @FXML
    private TableView<Curso> tblCursos;
    @FXML
    private TableColumn<Curso, Void> colSeleccionCurso;
    @FXML
    private TableColumn<Curso, String> colNombreCurso;
    @FXML
    private TableColumn<Curso, String> colDescripcion;
    @FXML
    private TableColumn<Curso, String> colHorario;
    @FXML
    private VBox vbxEstudiantes;
    @FXML
    private Label lblCurso;
    @FXML
    private TableView<Inscripcion> tblEstudiantes;
    @FXML
    private TableColumn<Inscripcion, Void> colSeleccionEstudiante;
    @FXML
    private TableColumn<Inscripcion, String> colNombreEstudiante;
    @FXML
    private TableColumn<Inscripcion, String> colApellidos;
    @FXML
    private TableColumn<Inscripcion, String> colMatricula;
    @FXML
    private TableColumn<Inscripcion, String> colCalificacion;
    @FXML
    private TableColumn<Inscripcion, String> colEstatus;

    private ServicioCurso servicioCurso;
    private ServicioInscripcion servicioInscripcion;
    private Curso cursoSeleccionado;

    /**
     * Recibe los servicios con los que se consultan los cursos y se
     * registran las calificaciones.
     *
     * @param servicioCurso servicio de cursos
     * @param servicioInscripcion servicio de inscripciones
     */
    public void configurarServicios(ServicioCurso servicioCurso,
            ServicioInscripcion servicioInscripcion) {
        this.servicioCurso = servicioCurso;
        this.servicioInscripcion = servicioInscripcion;
    }

    @FXML
    private void initialize() {
        colNombreCurso.setCellValueFactory(
                new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(
                new PropertyValueFactory<>("descripcion"));
        colHorario.setCellValueFactory(celda -> new SimpleStringProperty(
                formatearHorario(celda.getValue().getHorario())));
        colNombreEstudiante.setCellValueFactory(celda ->
                new SimpleStringProperty(
                        celda.getValue().getEstudiante().getNombre()));
        colApellidos.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getEstudiante().getApellidos()));
        colMatricula.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getMatriculaEstudiante()));
        colCalificacion.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getCalificacion() == null ? "-"
                : String.format("%.2f", celda.getValue().getCalificacion())));
        colEstatus.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getCalificacion() == null
                        ? "PENDIENTE" : "CALIFICADO"));
        configurarColumnaSeleccion(tblCursos, colSeleccionCurso);
        configurarColumnaSeleccion(tblEstudiantes, colSeleccionEstudiante);
        tblCursos.setPlaceholder(new Label("Busca un curso por su nombre"));
        tblEstudiantes.setPlaceholder(new Label(
                "El curso no tiene estudiantes que lo hayan concluido"));
    }

    @FXML
    private void buscarCursos() {
        try {
            List<Curso> cursosEncontrados =
                    servicioCurso.buscarCursosConcluidos(
                            txtNombreCurso.getText());
            tblCursos.setItems(FXCollections.observableArrayList(
                    cursosEncontrados));
            if (cursosEncontrados.isEmpty()) {
                // FA-01
                Utilidades.mostrarAlertaSimple("Sin resultados",
                        "No se encontraron cursos concluidos con ese nombre",
                        Alert.AlertType.INFORMATION);
            }
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple("Dato requerido",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void verEstudiantes() {
        Curso curso = tblCursos.getSelectionModel().getSelectedItem();
        if (curso == null) {
            Utilidades.mostrarAlertaSimple("Selección requerida",
                    "Selecciona el curso que deseas calificar.",
                    Alert.AlertType.WARNING);
            return;
        }
        cursoSeleccionado = curso;
        if (cargarEstudiantes()) {
            lblCurso.setText("Curso: " + curso.getNombre() + "   |   "
                    + formatearHorario(curso.getHorario()));
            mostrarPantalla(vbxEstudiantes, vbxCursos);
        }
    }

    @FXML
    private void volverACursos() {
        tblEstudiantes.getItems().clear();
        cursoSeleccionado = null;
        mostrarPantalla(vbxCursos, vbxEstudiantes);
    }

    @FXML
    private void calificar() {
        Inscripcion inscripcion = tblEstudiantes.getSelectionModel()
                .getSelectedItem();
        if (inscripcion == null) {
            Utilidades.mostrarAlertaSimple("Selección requerida",
                    "Selecciona el estudiante que deseas calificar.",
                    Alert.AlertType.WARNING);
            return;
        }
        try {
            servicioInscripcion.verificarSinCalificacion(inscripcion);
        } catch (IllegalArgumentException excepcion) {
            // FA-02
            Utilidades.mostrarAlertaSimple("Calificación existente",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
            return;
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
            return;
        }
        if (abrirCapturaCalificacion(inscripcion)) {
            cargarEstudiantes();
        }
    }

    @FXML
    private void finalizar() {
        ((Stage) tblEstudiantes.getScene().getWindow()).close();
    }

    private boolean cargarEstudiantes() {
        try {
            tblEstudiantes.setItems(FXCollections.observableArrayList(
                    servicioInscripcion.obtenerEstudiantesInscritos(
                            cursoSeleccionado.getNrc())));
            return true;
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
            return false;
        }
    }

    // Se reutiliza el servicio de esta ventana para no abrir otra conexión
    private boolean abrirCapturaCalificacion(Inscripcion inscripcion) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/vista/FXMLCapturaCalificacion.fxml"));
            Parent vista = cargador.load();
            FXMLCapturaCalificacionController controlador =
                    cargador.getController();
            controlador.cargarDatos(servicioInscripcion, inscripcion,
                    cursoSeleccionado);
            Stage ventana = new Stage();
            ventana.setTitle("Registrar calificación");
            ventana.setScene(new Scene(vista));
            ventana.initOwner(tblEstudiantes.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();
            return controlador.isCalificacionGuardada();
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No fue posible abrir la captura de calificación.",
                    Alert.AlertType.ERROR);
            return false;
        }
    }

    private void mostrarPantalla(VBox pantallaVisible, VBox pantallaOculta) {
        pantallaOculta.setVisible(false);
        pantallaOculta.setManaged(false);
        pantallaVisible.setVisible(true);
        pantallaVisible.setManaged(true);
    }

    // El prototipo marca la selección con un botón de opción por fila
    private <T> void configurarColumnaSeleccion(TableView<T> tabla,
            TableColumn<T, Void> columna) {
        columna.setCellFactory(celdas -> new TableCell<T, Void>() {
            private final RadioButton rbSeleccion = new RadioButton();

            {
                rbSeleccion.setOnAction(evento -> getTableView()
                        .getSelectionModel().select(getIndex()));
            }

            @Override
            protected void updateItem(Void elemento, boolean vacia) {
                super.updateItem(elemento, vacia);
                if (vacia) {
                    setGraphic(null);
                } else {
                    rbSeleccion.setSelected(getTableView()
                            .getSelectionModel().getSelectedIndex()
                            == getIndex());
                    setGraphic(rbSeleccion);
                }
            }
        });
        tabla.getSelectionModel().selectedIndexProperty().addListener(
                (propiedad, anterior, actual) -> tabla.refresh());
    }

    private String formatearHorario(Horario horario) {
        if (horario == null || horario.getDia() == null
                || horario.getEntrada() == null
                || horario.getSalida() == null) {
            return "";
        }
        return DIAS_SEMANA[horario.getDia() - 1] + " "
                + horario.getEntrada().format(FORMATO_HORA) + " - "
                + horario.getSalida().format(FORMATO_HORA);
    }
}
