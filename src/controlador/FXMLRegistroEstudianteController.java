package controlador;

import excepciones.DAOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import modelo.pojo.Estudiante;
import servicio.ServicioEstudiante;

public class FXMLRegistroEstudianteController {

    private static final String MENSAJE_ERROR_CONEXION =
            "Problemas en la conexión a la base de datos, intentar más tarde";

    @FXML
    private TextField campoMatricula;

    @FXML
    private TextField campoNombre;

    @FXML
    private TextField campoApellidos;

    private ServicioEstudiante servicioEstudiante;

    public void configurarServicio(ServicioEstudiante servicioEstudiante) {
        this.servicioEstudiante = servicioEstudiante;
    }

    @FXML
    private void registrarEstudiante() {
        Estudiante nuevoEstudiante = new Estudiante();
        nuevoEstudiante.setMatricula(campoMatricula.getText());
        nuevoEstudiante.setNombre(campoNombre.getText());
        nuevoEstudiante.setApellidos(campoApellidos.getText());

        try {
            String contrasenaTemporal = servicioEstudiante.registrarEstudiante(nuevoEstudiante);
            if (contrasenaTemporal != null) {
                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Registro exitoso",
                        "Registro exitoso\n\n"
                                + "Usuario: " + nuevoEstudiante.getMatricula() + "\n"
                                + "Contraseña temporal: " + contrasenaTemporal
                );
                limpiarCampos();
            } else {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Registro duplicado",
                        "Este registro ya existe"
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos inválidos",
                    ServicioEstudiante.MENSAJE_DATOS_INVALIDOS + "\n"
                            + excepcionValidacion.getMessage()
            );
        } catch (DAOException excepcionAccesoDatos) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    MENSAJE_ERROR_CONEXION
            );
        }
    }

    private void limpiarCampos() {
        campoMatricula.clear();
        campoNombre.clear();
        campoApellidos.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipoAlerta, String titulo, String mensaje) {
        Alert alerta = new Alert(tipoAlerta);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
