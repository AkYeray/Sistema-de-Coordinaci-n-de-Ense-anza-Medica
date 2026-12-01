/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IAsistenciaDAO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Asistencia;

/**
 *
 * @author akyer
 */
public class AsistenciaDAO implements IAsistenciaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Asistencia (fecha, horaEntrada, horaSalida, tipoRegistro, matricula) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Asistencia SET fecha = ?, horaEntrada = ?, horaSalida = ?, "
            + "tipoRegistro = ?, matricula = ? WHERE idAsistencia = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Asistencia WHERE idAsistencia = ?";

    private static final String SQL_SELECCIONAR_POR_MATRICULA =
            "SELECT idAsistencia, fecha, horaEntrada, horaSalida, tipoRegistro, matricula "
            + "FROM Asistencia WHERE matricula = ? ORDER BY fecha DESC, horaEntrada DESC";
    private static final String SQL_SELECCIONAR_POR_FECHA =
            "SELECT idAsistencia, fecha, horaEntrada, horaSalida, tipoRegistro, matricula "
            + "FROM Asistencia WHERE fecha = ? ORDER BY horaEntrada ASC";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT idAsistencia, fecha, horaEntrada, horaSalida, tipoRegistro, matricula "
            + "FROM Asistencia ORDER BY fecha DESC, idAsistencia DESC";

    @Override
    public void insertar(Asistencia asistencia) throws DAOException {
        if (asistencia == null) {
            throw new DAOException("La asistencia no puede ser nula.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, asistencia);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar la asistencia; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    asistencia.setIdAsistencia(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar la asistencia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Asistencia asistencia) throws DAOException {
        if (asistencia == null || asistencia.getIdAsistencia() == null) {
            throw new DAOException("La asistencia y su idAsistencia son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarParametros(ps, asistencia);
            ps.setInt(6, asistencia.getIdAsistencia());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una asistencia con el idAsistencia: " + asistencia.getIdAsistencia());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar la asistencia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idAsistencia) throws DAOException {
        if (idAsistencia == null) {
            throw new DAOException("El idAsistencia no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idAsistencia);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una asistencia con el idAsistencia: " + idAsistencia);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar la asistencia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Asistencia> buscarPorMatricula(String matricula) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_MATRICULA)) {

            ps.setString(1, matricula.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapearAsistencia(rs));
                }
                return asistencias;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar asistencias por matrícula: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Asistencia> buscarPorFecha(LocalDate fecha) throws DAOException {
        if (fecha == null) {
            throw new DAOException("La fecha no puede ser nula para buscar.");
        }
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_FECHA)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapearAsistencia(rs));
                }
                return asistencias;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar asistencias por fecha: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Asistencia> listarTodos() throws DAOException {
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                asistencias.add(mapearAsistencia(rs));
            }
            return asistencias;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar las asistencias: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Asistencia asistencia) throws SQLException {
        LocalDate fecha = asistencia.getFecha();
        LocalTime horaEntrada = asistencia.getHoraEntrada();
        LocalTime horaSalida = asistencia.getHoraSalida();

        if (fecha != null) {
            ps.setDate(1, Date.valueOf(fecha));
        } else {
            ps.setNull(1, Types.DATE);
        }

        if (horaEntrada != null) {
            ps.setTime(2, Time.valueOf(horaEntrada));
        } else {
            ps.setNull(2, Types.TIME);
        }

        if (horaSalida != null) {
            ps.setTime(3, Time.valueOf(horaSalida));
        } else {
            ps.setNull(3, Types.TIME);
        }

        ps.setString(4, asistencia.getTipoRegistro());
        ps.setString(5, asistencia.getMatricula());
    }

    private Asistencia mapearAsistencia(ResultSet rs) throws SQLException {
        Asistencia asistencia = new Asistencia();
        asistencia.setIdAsistencia(rs.getInt("idAsistencia"));

        Date sqlFecha = rs.getDate("fecha");
        if (sqlFecha != null) {
            asistencia.setFecha(sqlFecha.toLocalDate());
        }

        Time sqlHoraEntrada = rs.getTime("horaEntrada");
        if (sqlHoraEntrada != null) {
            asistencia.setHoraEntrada(sqlHoraEntrada.toLocalTime());
        }

        Time sqlHoraSalida = rs.getTime("horaSalida");
        if (sqlHoraSalida != null) {
            asistencia.setHoraSalida(sqlHoraSalida.toLocalTime());
        }

        asistencia.setTipoRegistro(rs.getString("tipoRegistro"));
        asistencia.setMatricula(rs.getString("matricula"));
        return asistencia;
    }
}
