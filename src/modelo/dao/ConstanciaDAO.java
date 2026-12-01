/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IConstanciaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Constancia;

/**
 *
 * @author akyer
 */
public class ConstanciaDAO implements IConstanciaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Constancia (estadoValidacion, matricula, nrc) VALUES (?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Constancia SET estadoValidacion = ?, matricula = ?, nrc = ? "
            + "WHERE idConstancia = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Constancia WHERE idConstancia = ?";
    private static final String SQL_SELECCIONAR_POR_ID =
            "SELECT idConstancia, estadoValidacion, matricula, nrc "
            + "FROM Constancia WHERE idConstancia = ?";
    private static final String SQL_SELECCIONAR_POR_INSCRIPCION =
            "SELECT idConstancia, estadoValidacion, matricula, nrc "
            + "FROM Constancia WHERE matricula = ? AND nrc = ?";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT idConstancia, estadoValidacion, matricula, nrc "
            + "FROM Constancia ORDER BY idConstancia";

    @Override
    public void insertar(Constancia constancia) throws DAOException {
        if (constancia == null) {
            throw new DAOException("La constancia no puede ser nula.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, constancia);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar la constancia; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    constancia.setIdConstancia(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar la constancia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Constancia constancia) throws DAOException {
        if (constancia == null || constancia.getIdConstancia() == null) {
            throw new DAOException("La constancia y su idConstancia son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarParametros(ps, constancia);
            ps.setInt(4, constancia.getIdConstancia());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una constancia con el idConstancia: " + constancia.getIdConstancia());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar la constancia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idConstancia) throws DAOException {
        if (idConstancia == null) {
            throw new DAOException("El idConstancia no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idConstancia);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró una constancia con el idConstancia: " + idConstancia);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar la constancia: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Constancia buscarPorId(Integer idConstancia) throws DAOException {
        if (idConstancia == null) {
            throw new DAOException("El idConstancia no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ID)) {

            ps.setInt(1, idConstancia);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearConstancia(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar la constancia por id: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Constancia buscarPorInscripcion(String matricula, Integer nrc) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        if (nrc == null) {
            throw new DAOException("El nrc no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_INSCRIPCION)) {

            ps.setString(1, matricula.trim());
            ps.setInt(2, nrc);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearConstancia(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar la constancia por inscripción: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Constancia> listarTodos() throws DAOException {
        List<Constancia> constancias = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                constancias.add(mapearConstancia(rs));
            }
            return constancias;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar las constancias: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Constancia constancia) throws SQLException {
        if (constancia.getEstadoValidacion() != null) {
            ps.setBoolean(1, constancia.getEstadoValidacion());
        } else {
            ps.setNull(1, Types.BOOLEAN);
        }
        ps.setString(2, constancia.getMatricula());
        if (constancia.getNrc() != null) {
            ps.setInt(3, constancia.getNrc());
        } else {
            ps.setNull(3, Types.INTEGER);
        }
    }

    private Constancia mapearConstancia(ResultSet rs) throws SQLException {
        Constancia constancia = new Constancia();
        constancia.setIdConstancia(rs.getInt("idConstancia"));
        constancia.setEstadoValidacion(rs.getBoolean("estadoValidacion"));
        constancia.setMatricula(rs.getString("matricula"));
        constancia.setNrc(rs.getInt("nrc"));
        return constancia;
    }
}
