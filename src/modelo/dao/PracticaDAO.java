/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IPracticaDAO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Practica;

/**
 *
 * @author akyer
 */
public class PracticaDAO implements IPracticaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Practica (fechaInicio, fechaFin, evaluacion, matricula, idHorario, idArea) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Practica SET fechaInicio = ?, fechaFin = ?, evaluacion = ?, "
            + "matricula = ?, idHorario = ?, idArea = ? WHERE idPractica = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Practica WHERE idPractica = ?";
    private static final String SQL_SELECCIONAR_POR_ID =
            "SELECT idPractica, fechaInicio, fechaFin, evaluacion, matricula, idHorario, idArea "
            + "FROM Practica WHERE idPractica = ?";
    private static final String SQL_SELECCIONAR_POR_ESTUDIANTE =
            "SELECT idPractica, fechaInicio, fechaFin, evaluacion, matricula, idHorario, idArea "
            + "FROM Practica WHERE matricula = ? ORDER BY fechaInicio DESC, idPractica DESC";
    private static final String SQL_SELECCIONAR_POR_AREA =
            "SELECT idPractica, fechaInicio, fechaFin, evaluacion, matricula, idHorario, idArea "
            + "FROM Practica WHERE idArea = ? ORDER BY fechaInicio DESC, idPractica DESC";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT idPractica, fechaInicio, fechaFin, evaluacion, matricula, idHorario, idArea "
            + "FROM Practica ORDER BY idPractica ASC";

    @Override
    public void insertar(Practica practica) throws DAOException {
        if (practica == null) {
            throw new DAOException("La práctica no puede ser nula.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, practica);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar la práctica; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    practica.setIdPractica(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar la práctica: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Practica practica) throws DAOException {
        if (practica == null || practica.getIdPractica() == null) {
            throw new DAOException("La práctica y su idPractica son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarParametros(ps, practica);
            ps.setInt(7, practica.getIdPractica());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una práctica con el idPractica: " + practica.getIdPractica());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar la práctica: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idPractica) throws DAOException {
        if (idPractica == null) {
            throw new DAOException("El idPractica no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idPractica);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una práctica con el idPractica: " + idPractica);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar la práctica: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Practica buscarPorId(Integer idPractica) throws DAOException {
        if (idPractica == null) {
            throw new DAOException("El idPractica no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ID)) {

            ps.setInt(1, idPractica);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPractica(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar la práctica por id: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Practica> buscarPorEstudiante(String matricula) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        List<Practica> practicas = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ESTUDIANTE)) {

            ps.setString(1, matricula.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    practicas.add(mapearPractica(rs));
                }
                return practicas;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar prácticas por estudiante: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Practica> buscarPorArea(Integer idArea) throws DAOException {
        if (idArea == null) {
            throw new DAOException("El idArea no puede ser nulo para buscar.");
        }
        List<Practica> practicas = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_AREA)) {

            ps.setInt(1, idArea);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    practicas.add(mapearPractica(rs));
                }
                return practicas;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar prácticas por área: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Practica> listarTodos() throws DAOException {
        List<Practica> practicas = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                practicas.add(mapearPractica(rs));
            }
            return practicas;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar las prácticas: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Practica practica) throws SQLException {
        LocalDate fechaInicio = practica.getFechaInicio();
        LocalDate fechaFin = practica.getFechaFin();

        if (fechaInicio != null) {
            ps.setDate(1, Date.valueOf(fechaInicio));
        } else {
            ps.setNull(1, Types.DATE);
        }

        if (fechaFin != null) {
            ps.setDate(2, Date.valueOf(fechaFin));
        } else {
            ps.setNull(2, Types.DATE);
        }

        if (practica.getEvaluacion() != null) {
            ps.setBoolean(3, practica.getEvaluacion());
        } else {
            ps.setNull(3, Types.BOOLEAN);
        }

        ps.setString(4, practica.getMatricula());

        if (practica.getIdHorario() != null) {
            ps.setInt(5, practica.getIdHorario());
        } else {
            ps.setNull(5, Types.INTEGER);
        }

        if (practica.getIdArea() != null) {
            ps.setInt(6, practica.getIdArea());
        } else {
            ps.setNull(6, Types.INTEGER);
        }
    }

    private Practica mapearPractica(ResultSet rs) throws SQLException {
        Practica practica = new Practica();
        practica.setIdPractica(rs.getInt("idPractica"));

        Date sqlFechaInicio = rs.getDate("fechaInicio");
        if (sqlFechaInicio != null) {
            practica.setFechaInicio(sqlFechaInicio.toLocalDate());
        }

        Date sqlFechaFin = rs.getDate("fechaFin");
        if (sqlFechaFin != null) {
            practica.setFechaFin(sqlFechaFin.toLocalDate());
        }

        practica.setEvaluacion(rs.getBoolean("evaluacion"));
        practica.setMatricula(rs.getString("matricula"));
        practica.setIdHorario(rs.getInt("idHorario"));
        practica.setIdArea(rs.getInt("idArea"));
        return practica;
    }
}
