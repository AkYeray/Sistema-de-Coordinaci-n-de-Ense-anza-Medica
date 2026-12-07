package sistemacoordinacionenseñanzamedica;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import utilidades.Utilidades;

public class SistemaCoordinacionEnseñanzaMedica extends Application {

    @Override
    public void start(Stage escenario) {
        try {
            Parent vista = FXMLLoader.load(getClass().getResource(
                    "/vista/FXMLInicioSesion.fxml"));
            escenario.setScene(new Scene(vista));
            escenario.setTitle("Inicio de sesión");
            escenario.show();
        } catch (IOException excepcion) {
            Utilidades.mostrarAlertaSimple("Error",
                    "No se pudo cargar el inicio de sesión.",
                    Alert.AlertType.ERROR);
        }
    }

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        launch(args);
    }
}
