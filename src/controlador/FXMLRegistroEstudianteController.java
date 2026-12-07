/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Controlador De la vista del CU-RegistrarEstudiante
 */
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
            boolean registrado = servicioEstudiante.registrarEstudiante(nuevoEstudiante);
            if (registrado) {
                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Registro exitoso",
                        "Registro exitoso"
                );
                limpiarCampos();
            } else {
                // FA-02
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Registro duplicado",
                        "Este registro ya existe"
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            // FA-01: se agrega el detalle para saber qué campo corregir
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos inválidos",
                    ServicioEstudiante.MENSAJE_DATOS_INVALIDOS + "\n"
                            + excepcionValidacion.getMessage()
            );
        } catch (DAOException excepcionAccesoDatos) {
            // EX-01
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
