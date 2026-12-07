package controlador;

import excepciones.DAOException;
import java.io.IOException;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.pojo.Estudiante;
import servicio.ServicioArea;
import servicio.ServicioEstudiante;
import servicio.ServicioPersonal;
import utilidades.Utilidades;

public class FXMLConsultarEstudianteController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String SIN_TUTOR = "Sin tutor asignado";
    private static final String SIN_AREA = "Sin área asignada";

    @FXML
    private TextField txtBusqueda;

    @FXML
    private TableView<Estudiante> tblEstudiantes;

    @FXML
    private TableColumn<Estudiante, Void> colSeleccion;

    @FXML
    private TableColumn<Estudiante, String> colMatricula;

    @FXML
    private TableColumn<Estudiante, String> colNombre;

    @FXML
    private TableColumn<Estudiante, String> colApellidos;

    @FXML
    private TableColumn<Estudiante, String> colTutor;

    @FXML
    private TableColumn<Estudiante, String> colArea;

    @FXML
    private Button botonActualizar;

    @FXML
    private Button botonAsignarArea;

    @FXML
    private Button botonAsignarTutor;

    private ServicioEstudiante servicioEstudiante;
    private ServicioArea servicioArea;
    private ServicioPersonal servicioPersonal;
    private String criterioBusqueda;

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
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colTutor.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getNombreTutor() != null
                        ? celda.getValue().getNombreTutor() : SIN_TUTOR));
        colArea.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getNombreArea() != null
                        ? celda.getValue().getNombreArea() : SIN_AREA));
        configurarColumnaSeleccion();
        tblEstudiantes.setPlaceholder(new Label("Busca un estudiante por su matrícula o nombre"));
        tblEstudiantes.getSelectionModel().selectedItemProperty().addListener(
                (propiedad, anterior, actual) -> establecerEstadoAcciones(actual));
        establecerEstadoAcciones(null);
    }

    @FXML
    private void buscarEstudiantes() {
        try {
            List<Estudiante> estudiantesEncontrados = servicioEstudiante.buscarEstudiantes(txtBusqueda.getText());
            criterioBusqueda = txtBusqueda.getText();
            tblEstudiantes.setItems(FXCollections.observableArrayList(estudiantesEncontrados));
            if (estudiantesEncontrados.isEmpty()) {
                Utilidades.mostrarAlertaSimple(
                        "Sin resultados",
                        "No se encontraron estudiantes",
                        Alert.AlertType.INFORMATION
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            Utilidades.mostrarAlertaSimple(
                    "Dato requerido",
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

    @FXML
    private void abrirActualizarEstudiante() {
        Estudiante estudianteSeleccionado = obtenerEstudianteSeleccionado();
        if (estudianteSeleccionado == null) {
            return;
        }

        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/vista/FXMLActualizarEstudiante.fxml"));
            Parent raizVista = cargadorVista.load();

            FXMLActualizarEstudianteController controladorActualizacion = cargadorVista.getController();
            controladorActualizacion.configurarServicio(servicioEstudiante);
            controladorActualizacion.cargarEstudiante(estudianteSeleccionado);

            Stage escenarioActualizacion = new Stage();
            escenarioActualizacion.setTitle("Actualizar Estudiante");
            escenarioActualizacion.setScene(new Scene(raizVista));
            escenarioActualizacion.initModality(Modality.APPLICATION_MODAL);
            escenarioActualizacion.showAndWait();

            recargarBusqueda(estudianteSeleccionado.getMatricula());

        } catch (IOException excepcionCargaVista) {
            Utilidades.mostrarAlertaSimple(
                    "Error de interfaz",
                    "No se pudo abrir la ventana de actualización de estudiante.",
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void abrirVentanaAsignarArea() {
        Estudiante estudianteSeleccionado = obtenerEstudianteSeleccionado();
        if (estudianteSeleccionado == null) {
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
            controladorAsignarArea.configurarDatos(estudianteSeleccionado, servicioEstudiante, servicioArea);

            Stage ventanaModal = new Stage();
            ventanaModal.setTitle("Asignar Área a Estudiante");
            ventanaModal.initModality(Modality.APPLICATION_MODAL);
            ventanaModal.setScene(new Scene(raizVista));
            ventanaModal.showAndWait();

            recargarBusqueda(estudianteSeleccionado.getMatricula());

        } catch (IOException excepcionCargaVista) {
            Utilidades.mostrarAlertaSimple(
                    "Error de interfaz",
                    "No fue posible abrir la ventana de asignar área.",
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void abrirVentanaAsignarTutor() {
        Estudiante estudianteSeleccionado = obtenerEstudianteSeleccionado();
        if (estudianteSeleccionado == null || servicioPersonal == null) {
            return;
        }

        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/vista/FXMLAsignarTutor.fxml"));
            Parent raizVista = cargadorVista.load();

            FXMLAsignarTutorController controladorAsignarTutor = cargadorVista.getController();
            controladorAsignarTutor.configurarDatos(estudianteSeleccionado, servicioEstudiante, servicioPersonal);

            Stage ventanaModal = new Stage();
            ventanaModal.setTitle("Asignar Tutor a Estudiante");
            ventanaModal.initModality(Modality.APPLICATION_MODAL);
            ventanaModal.setScene(new Scene(raizVista));
            ventanaModal.showAndWait();

            recargarBusqueda(estudianteSeleccionado.getMatricula());

        } catch (IOException excepcionCargaVista) {
            Utilidades.mostrarAlertaSimple(
                    "Error de interfaz",
                    "No fue posible abrir la ventana de asignar tutor.",
                    Alert.AlertType.ERROR
            );
        }
    }

    private Estudiante obtenerEstudianteSeleccionado() {
        Estudiante estudianteSeleccionado = tblEstudiantes.getSelectionModel().getSelectedItem();
        if (estudianteSeleccionado == null) {
            Utilidades.mostrarAlertaSimple(
                    "Selección requerida",
                    "Selecciona un estudiante de la tabla.",
                    Alert.AlertType.WARNING
            );
        }
        return estudianteSeleccionado;
    }

    private void recargarBusqueda(String matriculaSeleccionada) {
        try {
            List<Estudiante> estudiantesEncontrados = servicioEstudiante.buscarEstudiantes(criterioBusqueda);
            tblEstudiantes.setItems(FXCollections.observableArrayList(estudiantesEncontrados));
            for (Estudiante estudiante : estudiantesEncontrados) {
                if (estudiante.getMatricula().equals(matriculaSeleccionada)) {
                    tblEstudiantes.getSelectionModel().select(estudiante);
                    break;
                }
            }
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error de conexión",
                    MENSAJE_ERROR_CONEXION,
                    Alert.AlertType.ERROR
            );
        }
    }

    private void configurarColumnaSeleccion() {
        colSeleccion.setCellFactory(columna -> new TableCell<Estudiante, Void>() {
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
        tblEstudiantes.getSelectionModel().selectedIndexProperty().addListener(
                (propiedad, anterior, actual) -> tblEstudiantes.refresh());
    }

    private void establecerEstadoAcciones(Estudiante estudianteSeleccionado) {
        boolean sinSeleccion = estudianteSeleccionado == null;
        botonActualizar.setDisable(sinSeleccion);
        botonAsignarArea.setDisable(sinSeleccion);
        botonAsignarTutor.setDisable(sinSeleccion || estudianteSeleccionado.getIdTutor() != null);
    }
}
