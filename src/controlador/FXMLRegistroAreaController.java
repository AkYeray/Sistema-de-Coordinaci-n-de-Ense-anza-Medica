/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import excepciones.DAOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import modelo.pojo.Area;
import servicio.ServicioArea;
import utilidades.Utilidades;

/**
 *
 * @author akyer
 */
public class FXMLRegistroAreaController {
    @FXML
    private TextField campoNombreArea;

    @FXML
    private TextArea areaDescripcionArea;

    private ServicioArea servicioArea;

    public void configurarServicio(ServicioArea servicioArea) {
        this.servicioArea = servicioArea;
    }

    @FXML
    private void registrarArea() {
        Area nuevaArea = new Area();
        nuevaArea.setNombre(campoNombreArea.getText());
        nuevaArea.setDescripcion(areaDescripcionArea.getText());

        try {
            boolean registrada = servicioArea.registrarArea(nuevaArea);
            if (registrada) {
                Utilidades.mostrarAlertaSimple(
                        "Registro exitoso",
                        "El área fue registrada correctamente.",
                        Alert.AlertType.INFORMATION
                );
                limpiarCampos();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin cambios",
                        "No fue posible registrar el área.",
                        Alert.AlertType.WARNING
                );
            }
        } catch (IllegalArgumentException excepcionValidacion) {
            Utilidades.mostrarAlertaSimple(
                    "Datos inválidos",
                    excepcionValidacion.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            if (esRegistroDuplicado(excepcionAccesoDatos)) {
                Utilidades.mostrarAlertaSimple(
                        "Área duplicada",
                        "Ya existe un área registrada con ese nombre.",
                        Alert.AlertType.WARNING
                );
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Error de registro",
                        excepcionAccesoDatos.getMessage(),
                        Alert.AlertType.ERROR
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
        campoNombreArea.clear();
        areaDescripcionArea.clear();
    }
}
