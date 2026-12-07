/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.IAsistenciaDAO;
import interfaz.IEstudianteDAO;
import java.time.LocalDateTime;
import modelo.pojo.Asistencia;
import modelo.pojo.Estudiante;
import utilidades.ValidadorCampos;

/**
 * Autor: Hernandez Rivera Jhonatan Yeray Fecha creación: 05/12/2026
 * Descripción: clase intermedia de la clase AsistenciaDAO y su determinados
 * Controllers
 */
public class ServicioAsistencia {

    public enum EstadoValidacionAsistencia {
        LISTO_PARA_ENTRADA,
        LISTO_PARA_SALIDA,
        SIN_HORARIO,
        SIN_AREA
    }

    public static class ResultadoValidacionAsistencia {

        private final EstadoValidacionAsistencia estado;
        private final Integer numeroRegistroCurso;
        private final Integer identificadorArea;
        private final Asistencia asistenciaAbierta;

        public ResultadoValidacionAsistencia(
                EstadoValidacionAsistencia estado,
                Integer numeroRegistroCurso,
                Integer identificadorArea,
                Asistencia asistenciaAbierta
        ) {
            this.estado = estado;
            this.numeroRegistroCurso = numeroRegistroCurso;
            this.identificadorArea = identificadorArea;
            this.asistenciaAbierta = asistenciaAbierta;
        }

        public EstadoValidacionAsistencia getEstado() {
            return estado;
        }

        public Integer getNumeroRegistroCurso() {
            return numeroRegistroCurso;
        }

        public Integer getIdentificadorArea() {
            return identificadorArea;
        }

        public Asistencia getAsistenciaAbierta() {
            return asistenciaAbierta;
        }
    }

    /** Mensaje del FA-01 del CU-01. */
    public static final String MENSAJE_SIN_AREA =
            "Sin registro a área no puede registrar asistencia";
    /** Mensaje del FA-02 del CU-01. */
    public static final String MENSAJE_SIN_HORARIO =
            "Sin horario asignado no puede registrar asistencia";

    private final IAsistenciaDAO accesoDatosAsistencia;
    private final IEstudianteDAO accesoDatosEstudiante;

    public ServicioAsistencia(IAsistenciaDAO accesoDatosAsistencia, IEstudianteDAO accesoDatosEstudiante) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosAsistencia, "accesoDatosAsistencia");
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosEstudiante, "accesoDatosEstudiante");
        this.accesoDatosAsistencia = accesoDatosAsistencia;
        this.accesoDatosEstudiante = accesoDatosEstudiante;
    }

    public ResultadoValidacionAsistencia validarRequisitosEstudiante(String matriculaEstudiante) throws DAOException {
        String matriculaNormalizada = ValidadorCampos.normalizarTexto(matriculaEstudiante);
        ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada, "matrícula");

        // El CU-01 revisa primero el área (FA-01) y después el horario (FA-02)
        Estudiante estudiante = accesoDatosEstudiante.obtenerEstudiantePorMatricula(matriculaNormalizada);
        Integer identificadorArea = estudiante != null ? estudiante.getIdArea() : null;
        if (identificadorArea == null) {
            return new ResultadoValidacionAsistencia(
                    EstadoValidacionAsistencia.SIN_AREA,
                    null,
                    null,
                    null
            );
        }

        Integer numeroRegistroCurso = accesoDatosAsistencia.obtenerNumeroRegistroCursoInscrito(matriculaNormalizada);
        if (numeroRegistroCurso == null) {
            return new ResultadoValidacionAsistencia(
                    EstadoValidacionAsistencia.SIN_HORARIO,
                    null,
                    identificadorArea,
                    null
            );
        }

        Asistencia asistenciaAbierta = accesoDatosAsistencia.obtenerAsistenciaAbiertaPorMatricula(matriculaNormalizada);
        if (asistenciaAbierta != null) {
            return new ResultadoValidacionAsistencia(
                    EstadoValidacionAsistencia.LISTO_PARA_SALIDA,
                    numeroRegistroCurso,
                    identificadorArea,
                    asistenciaAbierta
            );
        }

        return new ResultadoValidacionAsistencia(
                EstadoValidacionAsistencia.LISTO_PARA_ENTRADA,
                numeroRegistroCurso,
                identificadorArea,
                null
        );
    }

    public boolean registrarEntradaAsistencia(String matriculaEstudiante) throws DAOException {
        String matriculaNormalizada = ValidadorCampos.normalizarTexto(matriculaEstudiante);
        ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada, "matrícula");

        ResultadoValidacionAsistencia validacion = validarRequisitosEstudiante(matriculaNormalizada);

        if (validacion.getEstado() == EstadoValidacionAsistencia.SIN_AREA) {
            throw new IllegalStateException(MENSAJE_SIN_AREA);
        }
        if (validacion.getEstado() == EstadoValidacionAsistencia.SIN_HORARIO) {
            throw new IllegalStateException(MENSAJE_SIN_HORARIO);
        }
        if (validacion.getEstado() == EstadoValidacionAsistencia.LISTO_PARA_SALIDA) {
            throw new IllegalStateException("El estudiante ya cuenta con una entrada registrada pendiente de salida.");
        }

        Asistencia nuevaAsistencia = new Asistencia(
                matriculaNormalizada,
                validacion.getNumeroRegistroCurso(),
                validacion.getIdentificadorArea(),
                LocalDateTime.now(),
                null
        );

        return accesoDatosAsistencia.registrarEntrada(nuevaAsistencia);
    }

    public boolean registrarSalidaAsistencia(String matriculaEstudiante) throws DAOException {
        String matriculaNormalizada = ValidadorCampos.normalizarTexto(matriculaEstudiante);
        ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada, "matrícula");

        ResultadoValidacionAsistencia validacion = validarRequisitosEstudiante(matriculaNormalizada);

        if (validacion.getEstado() == EstadoValidacionAsistencia.SIN_AREA) {
            throw new IllegalStateException("Sin registro a área no puede registrar salida");
        }
        if (validacion.getEstado() == EstadoValidacionAsistencia.SIN_HORARIO) {
            throw new IllegalStateException("Sin horario asignado no puede registrar salida");
        }
        if (validacion.getEstado() != EstadoValidacionAsistencia.LISTO_PARA_SALIDA || validacion.getAsistenciaAbierta() == null) {
            throw new IllegalStateException("El estudiante no tiene una entrada abierta para registrar salida.");
        }

        LocalDateTime momentoSalida = LocalDateTime.now();
        LocalDateTime momentoEntrada = validacion.getAsistenciaAbierta().getFechaHoraAsistencia();
        if (momentoEntrada != null && momentoSalida.isBefore(momentoEntrada)) {
            throw new IllegalArgumentException("La hora de salida no puede ser anterior a la hora de entrada.");
        }

        return accesoDatosAsistencia.registrarSalida(
                validacion.getAsistenciaAbierta().getIdAsistencia(),
                momentoSalida
        );
    }
}
