/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IInscripcionDAO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Inscripcion;

/**
 *
 * @author akyer
 */
public class InscripcionDAO implements IInscripcionDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Inscripcion (matricula, nrc, fechaInicio, fechaFin) VALUES (?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Inscripcion SET fechaInicio = ?, fechaFin = ? "
            + "WHERE matricula = ? AND nrc = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Inscripcion WHERE matricula = ? AND nrc = ?";
    private static final String SQL_SELECCIONAR_POR_LLAVE_PRIMARIA =
            "SELECT matricula, nrc, fechaInicio, fechaFin FROM Inscripcion "
            + "WHERE matricula = ? AND nrc = ?";
    private static final String SQL_SELECCIONAR_POR_MATRICULA =
            "SELECT matricula, nrc, fechaInicio, fechaFin FROM Inscripcion "
            + "WHERE matricula = ? ORDER BY fechaInicio DESC, nrc ASC";
    private static final String SQL_SELECCIONAR_POR_CURSO =
            "SELECT matricula, nrc, fechaInicio, fechaFin FROM Inscripcion "
            + "WHERE nrc = ? ORDER BY matricula ASC";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT matricula, nrc, fechaInicio, fechaFin FROM Inscripcion "
            + "ORDER BY fechaInicio DESC, matricula ASC, nrc ASC";

    @Override
    public void insertar(Inscripcion inscripcion) throws DAOException {
        if (inscripcion == null) {
            throw new DAOException("La inscripción no puede ser nula.");
        }
        if (inscripcion.getMatricula() == null || inscripcion.getMatricula().trim().isEmpty()) {
            throw new DAOException("La matrícula es obligatoria para insertar una inscripción.");
        }
        if (inscripcion.getNrc() == null) {
            throw new DAOException("El nrc es obligatorio para insertar una inscripción.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, inscripcion.getMatricula().trim());
            ps.setInt(2, inscripcion.getNrc());
            asignarFechas(ps, 3, inscripcion.getFechaInicio(), inscripcion.getFechaFin());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar la inscripción; no se afectaron filas.");
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar la inscripción: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Inscripcion inscripcion) throws DAOException {
        if (inscripcion == null
                || inscripcion.getMatricula() == null || inscripcion.getMatricula().trim().isEmpty()
                || inscripcion.getNrc() == null) {
            throw new DAOException("La inscripción, su matrícula y su nrc son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarFechas(ps, 1, inscripcion.getFechaInicio(), inscripcion.getFechaFin());
            ps.setString(3, inscripcion.getMatricula().trim());
            ps.setInt(4, inscripcion.getNrc());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una inscripción con matrícula "
                        + inscripcion.getMatricula() + " y nrc " + inscripcion.getNrc());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar la inscripción: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(String matricula, Integer nrc) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para eliminar.");
        }
        if (nrc == null) {
            throw new DAOException("El nrc no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setString(1, matricula.trim());
            ps.setInt(2, nrc);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una inscripción con matrícula "
                        + matricula + " y nrc " + nrc);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar la inscripción: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Inscripcion buscar(String matricula, Integer nrc) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        if (nrc == null) {
            throw new DAOException("El nrc no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_LLAVE_PRIMARIA)) {

            ps.setString(1, matricula.trim());
            ps.setInt(2, nrc);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearInscripcion(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar la inscripción: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Inscripcion> buscarPorMatricula(String matricula) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_MATRICULA)) {

            ps.setString(1, matricula.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inscripciones.add(mapearInscripcion(rs));
                }
                return inscripciones;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar inscripciones por matrícula: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Inscripcion> buscarPorCurso(Integer nrc) throws DAOException {
        if (nrc == null) {
            throw new DAOException("El nrc no puede ser nulo para buscar.");
        }
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_CURSO)) {

            ps.setInt(1, nrc);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inscripciones.add(mapearInscripcion(rs));
                }
                return inscripciones;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar inscripciones por curso: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Inscripcion> listarTodos() throws DAOException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                inscripciones.add(mapearInscripcion(rs));
            }
            return inscripciones;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar las inscripciones: " + ex.getMessage(), ex);
        }
    }

    private void asignarFechas(PreparedStatement ps, int indiceInicio, LocalDate fechaInicio, LocalDate fechaFin)
            throws SQLException {
        if (fechaInicio != null) {
            ps.setDate(indiceInicio, Date.valueOf(fechaInicio));
        } else {
            ps.setNull(indiceInicio, Types.DATE);
        }

        if (fechaFin != null) {
            ps.setDate(indiceInicio + 1, Date.valueOf(fechaFin));
        } else {
            ps.setNull(indiceInicio + 1, Types.DATE);
        }
    }

    private Inscripcion mapearInscripcion(ResultSet rs) throws SQLException {
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setMatricula(rs.getString("matricula"));
        inscripcion.setNrc(rs.getInt("nrc"));

        Date sqlFechaInicio = rs.getDate("fechaInicio");
        if (sqlFechaInicio != null) {
            inscripcion.setFechaInicio(sqlFechaInicio.toLocalDate());
        }

        Date sqlFechaFin = rs.getDate("fechaFin");
        if (sqlFechaFin != null) {
            inscripcion.setFechaFin(sqlFechaFin.toLocalDate());
        }
        return inscripcion;
    }
}
