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
import modelo.pojo.Curso;
import servicio.ServicioCurso;
import utilidades.Utilidades;
import utilidades.ValidadorCampos;
 
/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 05/12/2026
 *  Descripcion: Controlador De la vista del CU-RegistrarCurso
 */

public class FXMLRegistroCursoController {

    @FXML
    private TextField campoNumeroRegistroCurso;

    @FXML
    private TextField campoNombreCurso;

    @FXML
    private TextArea areaDescripcionCurso;

    private ServicioCurso servicioCurso;

    public void configurarServicio(ServicioCurso servicioCurso) {
        this.servicioCurso = servicioCurso;
    }

    @FXML
    private void registrarCurso() {
        String textoNumeroRegistro = ValidadorCampos.normalizarTexto(campoNumeroRegistroCurso.getText());
        if (textoNumeroRegistro.isEmpty()) {
            Utilidades.mostrarAlertaSimple(
                    "Campo obligatorio",
                    "El campo 'NRC' es obligatorio.",
                    Alert.AlertType.WARNING
            );
            return;
        }

        try {
            int numeroRegistroCurso = Integer.parseInt(textoNumeroRegistro);

            Curso nuevoCurso = new Curso();
            nuevoCurso.setNrc(numeroRegistroCurso);
            nuevoCurso.setNombre(campoNombreCurso.getText());
            nuevoCurso.setDescripcion(areaDescripcionCurso.getText());

            boolean registrado = servicioCurso.registrarCurso(nuevoCurso);
            if (registrado) {
                Utilidades.mostrarAlertaSimple(
                        "Registro exitoso",
                        "El curso fue registrado correctamente.",
                        Alert.AlertType.INFORMATION
                );
                limpiarCampos();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin cambios",
                        "No fue posible registrar el curso.",
                        Alert.AlertType.WARNING
                );
            }
        } catch (NumberFormatException excepcionFormatoNumero) {
            Utilidades.mostrarAlertaSimple(
                    "Dato inválido",
                    "El NRC debe ser un número entero válido.",
                    Alert.AlertType.WARNING
            );
        } catch (IllegalArgumentException excepcionValidacion) {
            Utilidades.mostrarAlertaSimple(
                    "Datos inválidos",
                    excepcionValidacion.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            if (esRegistroDuplicado(excepcionAccesoDatos)) {
                Utilidades.mostrarAlertaSimple(
                        "Curso duplicado",
                        "Ya existe un curso registrado con ese NRC.",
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
        campoNumeroRegistroCurso.clear();
        campoNombreCurso.clear();
        areaDescripcionCurso.clear();
    }
}
