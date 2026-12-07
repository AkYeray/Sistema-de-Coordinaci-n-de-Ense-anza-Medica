/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import excepciones.DAOException;
import java.time.LocalDate;
import java.time.LocalTime;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import modelo.pojo.Curso;
import modelo.pojo.Horario;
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

    @FXML
    private ComboBox<String> selectorDia;

    @FXML
    private ComboBox<LocalTime> selectorHoraEntrada;

    @FXML
    private ComboBox<LocalTime> selectorHoraSalida;

    private static final String[] DIAS_SEMANA = {"Lunes", "Martes",
        "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
    private static final LocalTime PRIMERA_HORA = LocalTime.of(7, 0);
    private static final LocalTime ULTIMA_HORA = LocalTime.of(21, 0);
    private static final int MINUTOS_ENTRE_HORAS = 30;

    private ServicioCurso servicioCurso;

    public void configurarServicio(ServicioCurso servicioCurso) {
        this.servicioCurso = servicioCurso;
    }

    @FXML
    private void initialize() {
        selectorDia.getItems().addAll(DIAS_SEMANA);
        LocalTime hora = PRIMERA_HORA;
        while (!hora.isAfter(ULTIMA_HORA)) {
            selectorHoraEntrada.getItems().add(hora);
            selectorHoraSalida.getItems().add(hora);
            hora = hora.plusMinutes(MINUTOS_ENTRE_HORAS);
        }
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
            nuevoCurso.setHorario(crearHorario());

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

    private Horario crearHorario() {
        Horario horario = new Horario();
        // El día se guarda como número: 1 = Lunes ... 7 = Domingo
        int indiceDia = selectorDia.getSelectionModel().getSelectedIndex();
        horario.setDia(indiceDia < 0 ? null : indiceDia + 1);
        LocalTime horaEntrada = selectorHoraEntrada.getValue();
        LocalTime horaSalida = selectorHoraSalida.getValue();
        // La BD guarda DATETIME; se usa la fecha del registro
        LocalDate fechaRegistro = LocalDate.now();
        if (horaEntrada != null) {
            horario.setEntrada(fechaRegistro.atTime(horaEntrada));
        }
        if (horaSalida != null) {
            horario.setSalida(fechaRegistro.atTime(horaSalida));
        }
        return horario;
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
        selectorDia.getSelectionModel().clearSelection();
        selectorHoraEntrada.getSelectionModel().clearSelection();
        selectorHoraSalida.getSelectionModel().clearSelection();
    }
}
