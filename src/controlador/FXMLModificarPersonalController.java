package controlador;

import excepciones.DAOException;
import java.io.IOException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.pojo.Personal;
import servicio.ServicioPersonal;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la búsqueda del CU-17 Modificar personal.
 */
public class FXMLModificarPersonalController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

    @FXML
    private TextField txtCriterio;
    @FXML
    private TableView<Personal> tblPersonal;
    @FXML
    private TableColumn<Personal, String> colNombre;
    @FXML
    private TableColumn<Personal, String> colApellidos;
    @FXML
    private TableColumn<Personal, String> colCorreo;
    @FXML
    private TableColumn<Personal, String> colRol;
    @FXML
    private TableColumn<Personal, Void> colModificar;

    private ServicioPersonal servicioPersonal;

    /**
     * Recibe el servicio con el que se busca y modifica al personal.
     *
     * @param servicioPersonal servicio de personal
     */
    public void configurarServicio(ServicioPersonal servicioPersonal) {
        this.servicioPersonal = servicioPersonal;
    }

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellidos.setCellValueFactory(
                new PropertyValueFactory<>("apellidos"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));
        configurarColumnaModificar();
        tblPersonal.setPlaceholder(new Label(
                "Busca al personal por su nombre o correo"));
    }

    @FXML
    private void buscarPersonal() {
        try {
            List<Personal> personalEncontrado =
                    servicioPersonal.buscarPersonal(txtCriterio.getText());
            tblPersonal.setItems(FXCollections.observableArrayList(
                    personalEncontrado));
            if (personalEncontrado.isEmpty()) {
                // FA-01
                Utilidades.mostrarAlertaSimple("Sin resultados",
                        "No se encontraron cuentas de personal con ese "
                        + "criterio de búsqueda",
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

    // El prototipo coloca un botón "Modificar" en cada fila
    private void configurarColumnaModificar() {
        colModificar.setCellFactory(columna ->
                new TableCell<Personal, Void>() {
            private final Button btnModificar = new Button("Modificar");

            {
                btnModificar.setOnAction(evento -> abrirEdicion(
                        getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void elemento, boolean vacia) {
                super.updateItem(elemento, vacia);
                setGraphic(vacia ? null : btnModificar);
            }
        });
    }

    // Se reutiliza el servicio de esta ventana para no abrir otra conexión
    private void abrirEdicion(Personal personal) {
        tblPersonal.getSelectionModel().select(personal);
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/vista/FXMLEdicionPersonal.fxml"));
            Parent vista = cargador.load();
            FXMLEdicionPersonalController controlador =
                    cargador.getController();
            controlador.cargarPersonal(servicioPersonal, personal);
            Stage ventana = new Stage();
            ventana.setTitle("Modificar personal");
            ventana.setScene(new Scene(vista));
            ventana.initOwner(tblPersonal.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();
            if (controlador.isPersonalActualizado()) {
                buscarPersonal();
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No fue posible abrir la edición del personal.",
                    Alert.AlertType.ERROR);
        }
    }
}
