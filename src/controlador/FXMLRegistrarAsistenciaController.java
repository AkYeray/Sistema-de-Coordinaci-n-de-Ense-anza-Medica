/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import excepciones.DAOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import modelo.pojo.Estudiante;
import servicio.ServicioAsistencia;
import utilidades.Utilidades;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 05/12/2026
 *  Descripcion: Controlador De la vista del CU-RegistrarAsistencia
 */
public class FXMLRegistrarAsistenciaController {

    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML
    private Label etiquetaMatriculaEstudiante;

    @FXML
    private Label etiquetaNombreEstudiante;

    @FXML
    private Label etiquetaFechaHoraEntrada;

    @FXML
    private Label etiquetaFechaHoraSalida;

    @FXML
    private Label etiquetaEstadoRequisitos;

    @FXML
    private Button botonRegistrarEntrada;

    @FXML
    private Button botonRegistrarSalida;

    private ServicioAsistencia servicioAsistencia;
    private Estudiante estudianteActual;

    public void configurarServicio(ServicioAsistencia servicioAsistencia) {
        this.servicioAsistencia = servicioAsistencia;
    }

    public void cargarEstudiante(Estudiante estudiante) {
        this.estudianteActual = estudiante;

        if (estudiante == null) {
            etiquetaMatriculaEstudiante.setText("-");
            etiquetaNombreEstudiante.setText("-");
            etiquetaFechaHoraEntrada.setText("-");
            etiquetaFechaHoraSalida.setText("-");
            etiquetaEstadoRequisitos.setText("Sin estudiante cargado");
            establecerBotones(false, false);
            return;
        }

        etiquetaMatriculaEstudiante.setText(estudiante.getMatricula());
        etiquetaNombreEstudiante.setText(estudiante.getNombre() + " " + 
                estudiante.getApellidos());
        evaluarEstadoAsistencia();
    }

    private void evaluarEstadoAsistencia() {
        LocalDateTime momentoActual = LocalDateTime.now();

        try {
            ServicioAsistencia.ResultadoValidacionAsistencia resultado =
                    servicioAsistencia.validarRequisitosEstudiante
        (estudianteActual.getMatricula());

            switch (resultado.getEstado()) {
                case LISTO_PARA_ENTRADA:
                    etiquetaFechaHoraEntrada.setText(momentoActual.format
        (FORMATO_FECHA_HORA));
                    etiquetaFechaHoraSalida.setText("Pendiente");
                    etiquetaEstadoRequisitos.setText("Listo para registrar "
                            + "entrada");
                    establecerBotones(true, false);
                    break;

                case LISTO_PARA_SALIDA:
                    LocalDateTime entradaRegistrada = resultado.getAsistenciaAbierta()
                            .getFechaHoraAsistencia();
                    etiquetaFechaHoraEntrada.setText(
                            entradaRegistrada != null ? entradaRegistrada.
                                    format(FORMATO_FECHA_HORA) : "-"
                    );
                    etiquetaFechaHoraSalida.setText(momentoActual.
                            format(FORMATO_FECHA_HORA));
                    etiquetaEstadoRequisitos.setText("Entrada activa - Listo "
                            + "para registrar salida");
                    establecerBotones(false, true);
                    break;

                case SIN_INSCRIPCION:
                    etiquetaFechaHoraEntrada.setText("-");
                    etiquetaFechaHoraSalida.setText("-");
                    etiquetaEstadoRequisitos.setText("Sin inscripción "
                            + "registrada");
                    establecerBotones(false, false);
                    Utilidades.mostrarAlertaSimple(
                            "Inscripción requerida",
                            "El estudiante no cuenta con una inscripción "
                                    + "registrada para registrar asistencia.",
                            Alert.AlertType.WARNING
                    );
                    break;

                case SIN_AREA:
                    etiquetaFechaHoraEntrada.setText("-");
                    etiquetaFechaHoraSalida.setText("-");
                    etiquetaEstadoRequisitos.setText("Sin área asignada");
                    establecerBotones(false, false);
                    Utilidades.mostrarAlertaSimple(
                            "Área requerida",
                            "El estudiante no tiene un área asignada para "
                                    + "registrar asistencia.",
                            Alert.AlertType.WARNING
                    );
                    break;
            }

        } catch (IllegalArgumentException excepcionValidacion) {
            establecerBotones(false, false);
            Utilidades.mostrarAlertaSimple(
                    "Datos inválidos",
                    excepcionValidacion.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            establecerBotones(false, false);
            Utilidades.mostrarAlertaSimple(
                    "Error de validación",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void registrarEntrada() {
        if (estudianteActual == null) {
            return;
        }

        try {
            boolean registrada = servicioAsistencia.registrarEntradaAsistencia
        (estudianteActual.getMatricula());
            if (registrada) {
                Utilidades.mostrarAlertaSimple(
                        "Entrada registrada",
                        "Registro de asistencia de entrada exitoso.",
                        Alert.AlertType.INFORMATION
                );
                evaluarEstadoAsistencia();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin registro",
                        "No fue posible registrar la entrada.",
                        Alert.AlertType.WARNING
                );
            }
        } catch (IllegalStateException | IllegalArgumentException 
                excepcionRegla) {
            Utilidades.mostrarAlertaSimple(
                    "Registro bloqueado",
                    excepcionRegla.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error al registrar entrada",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
    }

    @FXML
    private void registrarSalida() {
        if (estudianteActual == null) {
            return;
        }

        try {
            boolean registrada = servicioAsistencia.registrarSalidaAsistencia
        (estudianteActual.getMatricula());
            if (registrada) {
                Utilidades.mostrarAlertaSimple(
                        "Salida registrada",
                        "Registro de salida exitoso.",
                        Alert.AlertType.INFORMATION
                );
                evaluarEstadoAsistencia();
            } else {
                Utilidades.mostrarAlertaSimple(
                        "Sin registro",
                        "No fue posible registrar la salida.",
                        Alert.AlertType.WARNING
                );
            }
        } catch (IllegalStateException | IllegalArgumentException 
                excepcionRegla) {
            Utilidades.mostrarAlertaSimple(
                    "Registro bloqueado",
                    excepcionRegla.getMessage(),
                    Alert.AlertType.WARNING
            );
        } catch (DAOException excepcionAccesoDatos) {
            Utilidades.mostrarAlertaSimple(
                    "Error al registrar salida",
                    excepcionAccesoDatos.getMessage(),
                    Alert.AlertType.ERROR
            );
        }
    }

    private void establecerBotones(boolean habilitarEntrada, boolean 
            habilitarSalida) {
        if (botonRegistrarEntrada != null) {
            botonRegistrarEntrada.setDisable(!habilitarEntrada);
        }
        if (botonRegistrarSalida != null) {
            botonRegistrarSalida.setDisable(!habilitarSalida);
        }
    }
}
