/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IGuardiaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Guardia;

/**
 *
 * @author akyer
 */
public class GuardiaDAO implements IGuardiaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Guardia (zonaDeGuardia, matricula, idArea, idHorario) VALUES (?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Guardia SET zonaDeGuardia = ?, matricula = ?, idArea = ?, idHorario = ? "
            + "WHERE idGuardia = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Guardia WHERE idGuardia = ?";
    private static final String SQL_SELECCIONAR_POR_ID =
            "SELECT idGuardia, zonaDeGuardia, matricula, idArea, idHorario "
            + "FROM Guardia WHERE idGuardia = ?";
    private static final String SQL_SELECCIONAR_POR_ESTUDIANTE =
            "SELECT idGuardia, zonaDeGuardia, matricula, idArea, idHorario "
            + "FROM Guardia WHERE matricula = ? ORDER BY idGuardia";
    private static final String SQL_SELECCIONAR_POR_AREA =
            "SELECT idGuardia, zonaDeGuardia, matricula, idArea, idHorario "
            + "FROM Guardia WHERE idArea = ? ORDER BY idGuardia";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT idGuardia, zonaDeGuardia, matricula, idArea, idHorario "
            + "FROM Guardia ORDER BY idGuardia";

    @Override
    public void insertar(Guardia guardia) throws DAOException {
        if (guardia == null) {
            throw new DAOException("La guardia no puede ser nula.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, guardia);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar la guardia; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    guardia.setIdGuardia(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar la guardia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Guardia guardia) throws DAOException {
        if (guardia == null || guardia.getIdGuardia() == null) {
            throw new DAOException("La guardia y su idGuardia son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarParametros(ps, guardia);
            ps.setInt(5, guardia.getIdGuardia());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una guardia con el idGuardia: " + guardia.getIdGuardia());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar la guardia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idGuardia) throws DAOException {
        if (idGuardia == null) {
            throw new DAOException("El idGuardia no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idGuardia);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una guardia con el idGuardia: " + idGuardia);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar la guardia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Guardia buscarPorId(Integer idGuardia) throws DAOException {
        if (idGuardia == null) {
            throw new DAOException("El idGuardia no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ID)) {

            ps.setInt(1, idGuardia);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearGuardia(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar la guardia por id: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Guardia> buscarPorEstudiante(String matricula) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        List<Guardia> guardias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ESTUDIANTE)) {

            ps.setString(1, matricula.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    guardias.add(mapearGuardia(rs));
                }
                return guardias;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar guardias por estudiante: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Guardia> buscarPorArea(Integer idArea) throws DAOException {
        if (idArea == null) {
            throw new DAOException("El idArea no puede ser nulo para buscar.");
        }
        List<Guardia> guardias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_AREA)) {

            ps.setInt(1, idArea);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    guardias.add(mapearGuardia(rs));
                }
                return guardias;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar guardias por área: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Guardia> listarTodos() throws DAOException {
        List<Guardia> guardias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                guardias.add(mapearGuardia(rs));
            }
            return guardias;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar las guardias: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Guardia guardia) throws SQLException {
        ps.setString(1, guardia.getZonaDeGuardia());
        ps.setString(2, guardia.getMatricula());

        if (guardia.getIdArea() != null) {
            ps.setInt(3, guardia.getIdArea());
        } else {
            ps.setNull(3, Types.INTEGER);
        }

        if (guardia.getIdHorario() != null) {
            ps.setInt(4, guardia.getIdHorario());
        } else {
            ps.setNull(4, Types.INTEGER);
        }
    }

    private Guardia mapearGuardia(ResultSet rs) throws SQLException {
        Guardia guardia = new Guardia();
        guardia.setIdGuardia(rs.getInt("idGuardia"));
        guardia.setZonaDeGuardia(rs.getString("zonaDeGuardia"));
        guardia.setMatricula(rs.getString("matricula"));
        guardia.setIdArea(rs.getInt("idArea"));
        guardia.setIdHorario(rs.getInt("idHorario"));
        return guardia;
    }
}
