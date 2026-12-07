/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IAsistenciaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import modelo.pojo.Asistencia;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 06/12/2026
 *  Descripcion: clase que integra las consultas a la base de datos de
 *  Asistencia
 */
public class AsistenciaDAO implements IAsistenciaDAO {

    private static final String CONSULTA_INSERTAR_ASISTENCIA_ENTRADA =
            "INSERT INTO Asistencia (matricula, nrc, idArea,"
            + " fecha_hora_entrada, fecha_hora_salida) VALUES (?, ?, ?, ?, ?)";

    // El horario del estudiante es el del curso vigente en que está inscrito
    private static final String CONSULTA_VERIFICAR_INSCRIPCION =
            "SELECT i.nrc FROM Inscripcion i "
            + "INNER JOIN Curso c ON c.nrc = i.nrc "
            + "WHERE i.matricula = ? AND c.idHorario IS NOT NULL "
            + "AND CURDATE() BETWEEN i.fechaInicio AND i.fechaFin "
            + "ORDER BY i.fechaInicio DESC LIMIT 1";
    
    private static final String CONSULTA_ACTUALIZAR_SALIDA_ASISTENCIA =
            "UPDATE Asistencia SET fecha_hora_salida = ? WHERE id_asistencia = "
            + "? AND fecha_hora_salida IS NULL";

    private static final String CONSULTA_OBTENER_ASISTENCIA_ABIERTA =
            "SELECT id_asistencia, matricula, nrc, idArea, fecha_hora_entrada, "
            + "fecha_hora_salida "
            + "FROM Asistencia WHERE matricula = ? AND fecha_hora_salida "
            + "IS NULL "
            + "ORDER BY fecha_hora_entrada DESC LIMIT 1";

    private final Connection conexion;

    public AsistenciaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean registrarEntrada(Asistencia asistencia) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement
        (CONSULTA_INSERTAR_ASISTENCIA_ENTRADA)) {
            sentenciaPreparada.setString(1, asistencia.getMatricula());
            sentenciaPreparada.setInt(2, asistencia.getNumeroRegistroCurso());
            sentenciaPreparada.setInt(3, asistencia.getIdentificadorArea());
            // LocalDateTime se guarda tal cual; Timestamp lo convertiría a
            // la zona horaria del servidor (UTC) y adelantaría la hora
            sentenciaPreparada.setObject
        (4, asistencia.getFechaHoraAsistencia());

            if (asistencia.getFechaHoraSalida() != null) {
                sentenciaPreparada.setObject
        (5, asistencia.getFechaHoraSalida());
            } else {
                sentenciaPreparada.setNull(5, Types.TIMESTAMP);
            }

            int filasInsertadas = sentenciaPreparada.executeUpdate();
            return filasInsertadas > 0;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al registrar la entrada de asistencia"
                    + " en la base de datos.", excepcion);
        }
    }
    
    @Override
    public boolean registrarSalida(int identificadorAsistencia, 
            LocalDateTime fechaHoraSalida) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement
        (CONSULTA_ACTUALIZAR_SALIDA_ASISTENCIA)) {
            sentenciaPreparada.setObject(1, fechaHoraSalida);
            sentenciaPreparada.setInt(2, identificadorAsistencia);

            int filasActualizadas = sentenciaPreparada.executeUpdate();
            return filasActualizadas > 0;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al registrar la salida de asistencia en la base de datos.", excepcion);
        }
    }
    
    @Override
    public Asistencia obtenerAsistenciaAbiertaPorMatricula
        (String matriculaEstudiante) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement
        (CONSULTA_OBTENER_ASISTENCIA_ABIERTA)) {
            sentenciaPreparada.setString(1, matriculaEstudiante);

            try (ResultSet conjuntoResultados = sentenciaPreparada.
                    executeQuery()) {
                if (conjuntoResultados.next()) {
                    Asistencia asistencia = new Asistencia();
                    asistencia.setIdAsistencia(conjuntoResultados.getInt
                        ("id_asistencia"));
                    asistencia.setMatricula(conjuntoResultados.getString
                        ("matricula"));
                    asistencia.setNumeroRegistroCurso(conjuntoResultados.getInt
                        ("nrc"));
                    asistencia.setIdentificadorArea(conjuntoResultados.getInt
                        ("idArea"));
                    // Se lee como LocalDateTime para no aplicar la zona horaria
                    asistencia.setFechaHoraAsistencia(conjuntoResultados
                        .getObject("fecha_hora_entrada", LocalDateTime.class));
                    asistencia.setFechaHoraSalida(conjuntoResultados
                        .getObject("fecha_hora_salida", LocalDateTime.class));
                    return asistencia;
                }
                return null;
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al consultar si el estudiante tiene "
                    + "una asistencia abierta.", excepcion);
        }
    }
            

    @Override
    public boolean tieneInscripcionRegistrada(String matriculaEstudiante)
            throws DAOException {
        return obtenerNumeroRegistroCursoInscrito(matriculaEstudiante) != null;
    }

    @Override
    public Integer obtenerNumeroRegistroCursoInscrito
        (String matriculaEstudiante) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement
        (CONSULTA_VERIFICAR_INSCRIPCION)) {
            sentenciaPreparada.setString(1, matriculaEstudiante);

            try (ResultSet conjuntoResultados = 
                    sentenciaPreparada.executeQuery()) {
                if (conjuntoResultados.next()) {
                    return conjuntoResultados.getInt("nrc");
                }
                return null;
            }

        } catch (SQLException excepcion) {
            throw new DAOException
        ("Error al consultar la inscripción del estudiante.", excepcion);
        }
    } 
}
