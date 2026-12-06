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
                        "El estudiante fue registrado correctamente."
                );
                limpiarCampos();
            } else {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Sin cambios",
                        "No fue posible registrar al estudiante."
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos inválidos",
                    excepcionValidacion.getMessage()
            );
        } catch (DAOException excepcionAccesoDatos) {
            if (esRegistroDuplicado(excepcionAccesoDatos)) {
                mostrarAlerta(
                        Alert.AlertType.WARNING,
                        "Estudiante duplicado",
                        "Ya existe un estudiante registrado con esa matrícula."
                );
            } else {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error de base de datos",
                        excepcionAccesoDatos.getMessage()
                );
            }
        }
    }

    private boolean esRegistroDuplicado(DAOException excepcionAccesoDatos) {
        String mensaje = excepcionAccesoDatos.getMessage();
        if (mensaje == null) {
            return false;
        }
        String mensajeNormalizado = mensaje.toLowerCase();
        return mensajeNormalizado.contains("duplicado") || mensajeNormalizado.contains("ya existe");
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
