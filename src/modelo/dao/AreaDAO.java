/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IAreaDAO;
import modelo.ConexionBaseDatos;
import modelo.pojo.Area;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author akyer
 */

public class AreaDAO implements IAreaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Area (nombre) VALUES (?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Area SET nombre = ? WHERE idArea = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Area WHERE idArea = ?";
    private static final String SQL_SELECCIONAR_POR_ID =
            "SELECT idArea, nombre FROM Area WHERE idArea = ?";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT idArea, nombre FROM Area ORDER BY idArea";

    @Override
    public void insertar(Area area) throws DAOException {
        if (area == null) {
            throw new DAOException("El área no puede ser nula.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, area.getNombre());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar el área; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    area.setIdArea(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar el área: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Area area) throws DAOException {
        if (area == null || area.getIdArea() == null) {
            throw new DAOException("El área y su idArea son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            ps.setString(1, area.getNombre());
            ps.setInt(2, area.getIdArea());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un área con el idArea: " + area.getIdArea());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el área: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idArea) throws DAOException {
        if (idArea == null) {
            throw new DAOException("El idArea no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idArea);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un área con el idArea: " + idArea);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el área (verifique si está en uso): " + ex.getMessage(), ex);
        }
    }

    @Override
    public Area buscarPorId(Integer idArea) throws DAOException {
        if (idArea == null) {
            throw new DAOException("El idArea no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ID)) {

            ps.setInt(1, idArea);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearArea(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar el área por id: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Area> listarTodos() throws DAOException {
        List<Area> areas = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                areas.add(mapearArea(rs));
            }
            return areas;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar las áreas: " + ex.getMessage(), ex);
        }
    }

    private Area mapearArea(ResultSet rs) throws SQLException {
        Area area = new Area();
        area.setIdArea(rs.getInt("idArea"));
        area.setNombre(rs.getString("nombre"));
        return area;
    }

}

