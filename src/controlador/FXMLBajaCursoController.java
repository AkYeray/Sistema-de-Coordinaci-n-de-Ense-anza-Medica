package controlador;

import excepciones.DAOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.pojo.Curso;
import modelo.pojo.Horario;
import servicio.ServicioCurso;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la vista del CU-11 Dar de baja curso.
 */
public class FXMLBajaCursoController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String[] DIAS_SEMANA = {"Lunes", "Martes",
        "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private TextField txtNombreCurso;
    @FXML
    private TableView<Curso> tblCursos;
    @FXML
    private TableColumn<Curso, Void> colSeleccion;
    @FXML
    private TableColumn<Curso, String> colNombre;
    @FXML
    private TableColumn<Curso, String> colDescripcion;
    @FXML
    private TableColumn<Curso, String> colHorario;
    @FXML
    private TableColumn<Curso, String> colEstatus;

    private ServicioCurso servicioCurso;

    /**
     * Recibe el servicio con el que se consultan y dan de baja los cursos.
     *
     * @param servicioCurso servicio de cursos
     */
    public void configurarServicio(ServicioCurso servicioCurso) {
        this.servicioCurso = servicioCurso;
    }

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(
                new PropertyValueFactory<>("descripcion"));
        colHorario.setCellValueFactory(celda -> new SimpleStringProperty(
                formatearHorario(celda.getValue().getHorario())));
        colEstatus.setCellValueFactory(celda -> new SimpleStringProperty(
                Boolean.TRUE.equals(celda.getValue().getEstatus())
                        ? "ACTIVO" : "INACTIVO"));
        configurarColumnaSeleccion();
        tblCursos.setPlaceholder(new Label("Busca un curso por su nombre"));
    }

    @FXML
    private void buscarCursos() {
        try {
            List<Curso> cursosEncontrados = servicioCurso.buscarCursosActivos(
                    txtNombreCurso.getText());
            tblCursos.setItems(FXCollections.observableArrayList(
                    cursosEncontrados));
            if (cursosEncontrados.isEmpty()) {
                // FA-02
                Utilidades.mostrarAlertaSimple("Sin resultados",
                        "No se encontraron cursos con ese nombre",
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
    private void darDeBajaCurso() {
        Curso cursoSeleccionado = tblCursos.getSelectionModel()
                .getSelectedItem();
        if (cursoSeleccionado == null) {
            Utilidades.mostrarAlertaSimple("Selección requerida",
                    "Selecciona el curso que deseas dar de baja.",
                    Alert.AlertType.WARNING);
            return;
        }
        if (!confirmarBaja(cursoSeleccionado)) {
            // FA-01
            Utilidades.mostrarAlertaSimple("Operación cancelada",
                    "Operación cancelada", Alert.AlertType.INFORMATION);
            return;
        }
        try {
            if (servicioCurso.darDeBajaCurso(cursoSeleccionado)) {
                tblCursos.getItems().remove(cursoSeleccionado);
                tblCursos.getSelectionModel().clearSelection();
                Utilidades.mostrarAlertaSimple("Confirmación",
                        "Curso dado de baja exitosamente",
                        Alert.AlertType.INFORMATION);
            } else {
                // Otro usuario pudo darlo de baja después de la búsqueda
                tblCursos.getItems().remove(cursoSeleccionado);
                Utilidades.mostrarAlertaSimple("Sin cambios",
                        "El curso ya no está activo.",
                        Alert.AlertType.WARNING);
            }
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    private boolean confirmarBaja(Curso curso) {
        ButtonType btnConfirmar = new ButtonType("Confirmar",
                ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar",
                ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Está seguro de dar de baja el curso "
                + curso.getNombre() + "?", btnCancelar, btnConfirmar);
        confirmacion.setTitle("Confirmación de baja");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == btnConfirmar;
    }

    // El prototipo marca la selección con un botón de opción por fila
    private void configurarColumnaSeleccion() {
        colSeleccion.setCellFactory(columna -> new TableCell<Curso, Void>() {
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
        tblCursos.getSelectionModel().selectedIndexProperty().addListener(
                (propiedad, anterior, actual) -> tblCursos.refresh());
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
