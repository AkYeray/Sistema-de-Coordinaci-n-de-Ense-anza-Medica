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

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Abre las ventanas de los casos de uso con una conexión a la
 * base de datos que se cierra al cerrar la ventana.
 */
public class GestorVentanas {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";
    private static final String MENSAJE_ERROR_VISTA =
            "No se pudo abrir la ventana solicitada.";

    private GestorVentanas() {}

    /**
     * Prepara el controlador de una vista con la conexión que usará.
     *
     * @param <T> tipo del controlador de la vista
     */
    public interface ConfiguracionVista<T> {

        /**
         * Entrega al controlador los servicios que necesita.
         *
         * @param controlador controlador de la vista cargada
         * @param conexion conexión abierta mientras la ventana exista
         * @throws DAOException si falla una consulta previa a mostrarla
         */
        void configurar(T controlador, Connection conexion)
                throws DAOException;
    }

    /**
     * Abre una vista como ventana modal y espera a que se cierre.
     *
     * @param <T> tipo del controlador de la vista
     * @param propietaria ventana desde la que se abre
     * @param rutaVista ruta del archivo FXML dentro de src
     * @param titulo título de la nueva ventana
     * @param configuracion preparación del controlador
     */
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

    /**
     * Regresa a la pantalla de inicio de sesión en la misma ventana.
     *
     * @param ventana ventana del usuario que cierra sesión
     */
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
            // La ventana ya se cerró; no hay nada que avisar al usuario
        }
    }
}
