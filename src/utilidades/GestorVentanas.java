package utilidades;

import excepciones.DAOException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import modelo.ConexionBaseDatos;

public class GestorVentanas {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la ventana solicitada.";

    private GestorVentanas() {}

    public interface ConfiguracionVista<T> {

        void configurar(T controlador, Connection conexion)
                throws DAOException;
    }

    public static <T> void abrirVentanaModal(Window propietaria,
            String rutaVista, String titulo,
            ConfiguracionVista<T> configuracion) {
        Connection conexion = null;
        try {
            conexion = ConexionBaseDatos.obtenerConexion();
            FXMLLoader cargador = new FXMLLoader(
                    GestorVentanas.class.getResource(rutaVista));
            Parent vista = cargador.load();
            configuracion.configurar(cargador.getController(), conexion);
            Stage ventana = new Stage();
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(vista));
            ventana.initOwner(propietaria);
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();
        } catch (SQLException excepcion) {
            Utilidades.mostrarAlertaSimple("Error de conexión",
                    MENSAJE_ERROR_CONEXION, Alert.AlertType.ERROR);
        } catch (DAOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    excepcion.getMessage(), Alert.AlertType.ERROR);
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    MENSAJE_ERROR_VISTA, Alert.AlertType.ERROR);
        } finally {
            cerrarConexion(conexion);
        }
    }

    public static void cerrarSesion(Stage ventana) {
        try {
            Parent vista = FXMLLoader.load(GestorVentanas.class.getResource(
                    "/vista/FXMLInicioSesion.fxml"));
            ventana.setScene(new Scene(vista));
            ventana.setTitle("Inicio de sesión");
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo cerrar la sesión.", Alert.AlertType.ERROR);
        }
    }

    private static void cerrarConexion(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException excepcion) {
        }
    }
}
