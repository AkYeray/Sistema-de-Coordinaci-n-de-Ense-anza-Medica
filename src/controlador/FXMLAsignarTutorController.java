package controlador;

import excepciones.DAOException;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import modelo.pojo.Estudiante;
import modelo.pojo.Personal;
import servicio.ServicioEstudiante;
import servicio.ServicioPersonal;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la vista del CU-07 Asignar tutor.
 */
public class FXMLAsignarTutorController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String MENSAJE_SIN_TUTORES =
            "No hay tutores registrados";

    @FXML
    private Label lblMatricula;
    @FXML
    private Label lblNombre;
    @FXML
    private Label lblApellidos;
    @FXML
    private TableView<Personal> tblTutores;
    @FXML
    private TableColumn<Personal, Void> colSeleccion;
    @FXML
    private TableColumn<Personal, String> colNombre;
    @FXML
    private TableColumn<Personal, Integer> colNumeroPersonal;
    @FXML
    private Button btnAsignar;

    private Estudiante estudiante;
    private ServicioEstudiante servicioEstudiante;
    private ServicioPersonal servicioPersonal;

    /**
     * Recibe el estudiante y los servicios, muestra los datos del estudiante
     * y carga los tutores que se le pueden asignar.
     *
     * @param estudiante estudiante consultado, sin tutor asignado
     * @param servicioEstudiante servicio con el que se asigna el tutor
     * @param servicioPersonal servicio con el que se consultan los tutores
     */
    public void configurarDatos(Estudiante estudiante,
            ServicioEstudiante servicioEstudiante,
            ServicioPersonal servicioPersonal) {
        this.estudiante = estudiante;
        this.servicioEstudiante = servicioEstudiante;
        this.servicioPersonal = servicioPersonal;
        lblMatricula.setText(estudiante.getMatricula());
        lblNombre.setText(estudiante.getNombre());
        lblApellidos.setText(estudiante.getApellidos());
        cargarTutores();
    }

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getNombre() + " "
                + celda.getValue().getApellidos()));
        colNumeroPersonal.setCellValueFactory(
                new PropertyValueFactory<>("idPersonal"));
        configurarColumnaSeleccion();
        tblTutores.setPlaceholder(new Label(MENSAJE_SIN_TUTORES));
    }

    private void cargarTutores() {
        try {
            List<Personal> tutores = servicioPersonal.obtenerTutores();
            tblTutores.setItems(FXCollections.observableArrayList(tutores));
            if (tutores.isEmpty()) {
                btnAsignar.setDisable(true);
                // FA-01; se muestra cuando la ventana ya está visible
                Platform.runLater(() -> Utilidades.mostrarAlertaSimple(
                        "Sin tutores", MENSAJE_SIN_TUTORES,
                        Alert.AlertType.INFORMATION));
            }
        } catch (DAOException excepcion) {
            btnAsignar.setDisable(true);
            // EX-01
            Platform.runLater(() -> Utilidades.mostrarAlertaSimple(
                    "Error de conexión", MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR));
        }
    }

    @FXML
    private void asignarTutor() {
        Personal tutorSeleccionado = tblTutores.getSelectionModel()
                .getSelectedItem();
        if (tutorSeleccionado == null) {
            Utilidades.mostrarAlertaSimple("Selección requerida",
                    "Selecciona el tutor que deseas asignar.",
                    Alert.AlertType.WARNING);
            return;
        }
        try {
            if (servicioEstudiante.asignarTutorAEstudiante(
                    estudiante.getMatricula(),
                    tutorSeleccionado.getIdPersonal())) {
                Utilidades.mostrarAlertaSimple("Asignación exitosa",
                        "Asignación exitosa", Alert.AlertType.INFORMATION);
            } else {
                // Otro usuario pudo asignarle tutor después de la consulta
                Utilidades.mostrarAlertaSimple("Sin cambios",
                        "El estudiante ya tiene un tutor asignado",
                        Alert.AlertType.WARNING);
            }
            cerrarVentana();
        } catch (IllegalArgumentException excepcion) {
            Utilidades.mostrarAlertaSimple("Datos inválidos",
                    excepcion.getMessage(), Alert.AlertType.WARNING);
        } catch (DAOException excepcion) {
            // EX-01
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        }
    }

    // El tutor se marca con un botón de opción por fila, como en el CU-11
    private void configurarColumnaSeleccion() {
        colSeleccion.setCellFactory(columna ->
                new TableCell<Personal, Void>() {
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
        tblTutores.getSelectionModel().selectedIndexProperty().addListener(
                (propiedad, anterior, actual) -> tblTutores.refresh());
    }

    private void cerrarVentana() {
        ((Stage) tblTutores.getScene().getWindow()).close();
    }
}
