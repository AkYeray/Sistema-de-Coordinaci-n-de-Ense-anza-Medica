/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IPersonalDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Personal;

/**
 *
 * @author akyer
 */
public class PersonalDAO implements IPersonalDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Personal (nombre, correo, rol, estatus) VALUES (?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Personal SET nombre = ?, correo = ?, rol = ?, estatus = ? WHERE id_tutor = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Personal WHERE id_tutor = ?";
    private static final String SQL_SELECCIONAR_POR_ID =
            "SELECT id_tutor, nombre, correo, rol, estatus FROM Personal WHERE id_tutor = ?";
    private static final String SQL_SELECCIONAR_POR_CORREO =
            "SELECT id_tutor, nombre, correo, rol, estatus FROM Personal WHERE correo = ?";
    private static final String SQL_SELECCIONAR_POR_ROL =
            "SELECT id_tutor, nombre, correo, rol, estatus FROM Personal "
            + "WHERE rol = ? ORDER BY nombre ASC";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT id_tutor, nombre, correo, rol, estatus FROM Personal "
            + "ORDER BY id_tutor ASC";

    @Override
    public void insertar(Personal personal) throws DAOException {
        if (personal == null) {
            throw new DAOException("El personal no puede ser nulo.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, personal);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar el registro de personal; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    personal.setIdPersonal(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar el personal: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Personal personal) throws DAOException {
        if (personal == null || personal.getIdPersonal() == null) {
            throw new DAOException("El personal y su idPersonal son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarParametros(ps, personal);
            ps.setInt(5, personal.getIdPersonal());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un registro de personal con el id_tutor: " + personal.getIdPersonal());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el personal: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idTutor) throws DAOException {
        if (idTutor == null) {
            throw new DAOException("El idTutor no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idTutor);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un registro de personal con el id_tutor: " + idTutor);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el personal: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Personal buscarPorId(Integer idTutor) throws DAOException {
        if (idTutor == null) {
            throw new DAOException("El idTutor no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ID)) {

            ps.setInt(1, idTutor);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPersonal(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar el personal por id: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Personal buscarPorCorreo(String correo) throws DAOException {
        if (correo == null || correo.trim().isEmpty()) {
            throw new DAOException("El correo no puede ser nulo o vacío para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_CORREO)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPersonal(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar el personal por correo: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Personal> buscarPorRol(String rol) throws DAOException {
        if (rol == null || rol.trim().isEmpty()) {
            throw new DAOException("El rol no puede ser nulo o vacío para buscar.");
        }
        List<Personal> lista = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ROL)) {

            ps.setString(1, rol.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPersonal(rs));
                }
                return lista;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar personal por rol: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Personal> listarTodos() throws DAOException {
        List<Personal> lista = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearPersonal(rs));
            }
            return lista;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar el personal: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Personal personal) throws SQLException {
        ps.setString(1, personal.getNombre());
        ps.setString(2, personal.getCorreo());
        ps.setString(3, personal.getRol());
        if (personal.getEstatus() != null) {
            ps.setBoolean(4, personal.getEstatus());
        } else {
            ps.setNull(4, Types.BOOLEAN);
        }
    }

    private Personal mapearPersonal(ResultSet rs) throws SQLException {
        Personal personal = new Personal();
        personal.setIdPersonal(rs.getInt("id_tutor"));
        personal.setNombre(rs.getString("nombre"));
        personal.setCorreo(rs.getString("correo"));
        personal.setRol(rs.getString("rol"));
        personal.setEstatus(rs.getBoolean("estatus"));
        return personal;
    }
}
