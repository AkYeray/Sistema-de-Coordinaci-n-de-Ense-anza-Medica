/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IHorarioDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Horario;

/**
 *
 * @author akyer
 */
public class HorarioDAO implements IHorarioDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Horario (dia, Entrada, Salida) VALUES (?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Horario SET dia = ?, Entrada = ?, Salida = ? WHERE idHorario = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Horario WHERE idHorario = ?";
    private static final String SQL_SELECCIONAR_POR_ID =
            "SELECT idHorario, dia, Entrada, Salida FROM Horario WHERE idHorario = ?";
    private static final String SQL_SELECCIONAR_POR_DIA =
            "SELECT idHorario, dia, Entrada, Salida FROM Horario "
            + "WHERE dia = ? ORDER BY Entrada ASC";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT idHorario, dia, Entrada, Salida FROM Horario "
            + "ORDER BY dia ASC, Entrada ASC";

    @Override
    public void insertar(Horario horario) throws DAOException {
        if (horario == null) {
            throw new DAOException("El horario no puede ser nulo.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, horario);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar el horario; no se afectaron filas.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    horario.setIdHorario(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar el horario: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Horario horario) throws DAOException {
        if (horario == null || horario.getIdHorario() == null) {
            throw new DAOException("El horario y su idHorario son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            asignarParametros(ps, horario);
            ps.setInt(4, horario.getIdHorario());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un horario con el idHorario: " + horario.getIdHorario());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el horario: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer idHorario) throws DAOException {
        if (idHorario == null) {
            throw new DAOException("El idHorario no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, idHorario);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un horario con el idHorario: " + idHorario);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el horario: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Horario buscarPorId(Integer idHorario) throws DAOException {
        if (idHorario == null) {
            throw new DAOException("El idHorario no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_ID)) {

            ps.setInt(1, idHorario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearHorario(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar el horario por id: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Horario> buscarPorDia(Integer dia) throws DAOException {
        if (dia == null) {
            throw new DAOException("El día no puede ser nulo para buscar.");
        }
        List<Horario> horarios = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_DIA)) {

            ps.setInt(1, dia);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    horarios.add(mapearHorario(rs));
                }
                return horarios;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar horarios por día: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Horario> listarTodos() throws DAOException {
        List<Horario> horarios = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                horarios.add(mapearHorario(rs));
            }
            return horarios;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar los horarios: " + ex.getMessage(), ex);
        }
    }

    private void asignarParametros(PreparedStatement ps, Horario horario) throws SQLException {
        if (horario.getDia() != null) {
            ps.setInt(1, horario.getDia());
        } else {
            ps.setNull(1, Types.INTEGER);
        }

        LocalDateTime entrada = horario.getEntrada();
        if (entrada != null) {
            ps.setTimestamp(2, Timestamp.valueOf(entrada));
        } else {
            ps.setNull(2, Types.TIMESTAMP);
        }

        LocalDateTime salida = horario.getSalida();
        if (salida != null) {
            ps.setTimestamp(3, Timestamp.valueOf(salida));
        } else {
            ps.setNull(3, Types.TIMESTAMP);
        }
    }

    private Horario mapearHorario(ResultSet rs) throws SQLException {
        Horario horario = new Horario();
        horario.setIdHorario(rs.getInt("idHorario"));
        horario.setDia(rs.getInt("dia"));

        Timestamp sqlEntrada = rs.getTimestamp("Entrada");
        if (sqlEntrada != null) {
            horario.setEntrada(sqlEntrada.toLocalDateTime());
        }

        Timestamp sqlSalida = rs.getTimestamp("Salida");
        if (sqlSalida != null) {
            horario.setSalida(sqlSalida.toLocalDateTime());
        }
        return horario;
    }
}