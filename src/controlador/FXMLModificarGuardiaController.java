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
import modelo.pojo.Guardia;
import servicio.ServicioGuardia;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Controlador de la búsqueda del CU-15 Modificar guardia.
 */
public class FXMLModificarGuardiaController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

    @FXML
    private TextField txtNombreGuardia;
    @FXML
    private TableView<Guardia> tblGuardias;
    @FXML
    private TableColumn<Guardia, String> colNombre;
    @FXML
    private TableColumn<Guardia, String> colDescripcion;
    @FXML
    private TableColumn<Guardia, Void> colModificar;

    private ServicioGuardia servicioGuardia;

    /**
     * Recibe el servicio con el que se buscan y modifican las guardias.
     *
     * @param servicioGuardia servicio de guardias
     */
    public void configurarServicio(ServicioGuardia servicioGuardia) {
        this.servicioGuardia = servicioGuardia;
    }

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(
                new PropertyValueFactory<>("descripcion"));
        configurarColumnaModificar();
        tblGuardias.setPlaceholder(new Label(
                "Busca una guardia por su nombre"));
    }

    @FXML
    private void buscarGuardias() {
        try {
            List<Guardia> guardiasEncontradas =
                    servicioGuardia.buscarGuardias(
                            txtNombreGuardia.getText());
            tblGuardias.setItems(FXCollections.observableArrayList(
                    guardiasEncontradas));
            if (guardiasEncontradas.isEmpty()) {
                // FA-01
                Utilidades.mostrarAlertaSimple("Sin resultados",
                        "No se encontraron guardias con ese nombre",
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
                new TableCell<Guardia, Void>() {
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
    private void abrirEdicion(Guardia guardia) {
        tblGuardias.getSelectionModel().select(guardia);
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(
                    "/vista/FXMLEdicionGuardia.fxml"));
            Parent vista = cargador.load();
            FXMLEdicionGuardiaController controlador =
                    cargador.getController();
            controlador.cargarGuardia(servicioGuardia, guardia);
            Stage ventana = new Stage();
            ventana.setTitle("Modificar guardia");
            ventana.setScene(new Scene(vista));
            ventana.initOwner(tblGuardias.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();
            if (controlador.isGuardiaActualizada()) {
                buscarGuardias();
            }
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No fue posible abrir la edición de la guardia.",
                    Alert.AlertType.ERROR);
        }
    }
}
