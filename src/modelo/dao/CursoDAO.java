/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.ICursoDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Curso;

/**
 *
 * @author akyer
 */
public class CursoDAO implements ICursoDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Curso (nrc, nombre, descripcion, idHorario) VALUES (?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Curso SET nombre = ?, descripcion = ?, idHorario = ? WHERE nrc = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Curso WHERE nrc = ?";
    private static final String SQL_SELECCIONAR_POR_NRC =
            "SELECT nrc, nombre, descripcion, idHorario FROM Curso WHERE nrc = ?";
    private static final String SQL_SELECCIONAR_POR_HORARIO =
            "SELECT nrc, nombre, descripcion, idHorario FROM Curso WHERE idHorario = ? ORDER BY nrc";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT nrc, nombre, descripcion, idHorario FROM Curso ORDER BY nrc";

    @Override
    public void insertar(Curso curso) throws DAOException {
        if (curso == null) {
            throw new DAOException("El curso no puede ser nulo.");
        }
            try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {

            if (curso.getNrc() != null) {
                ps.setInt(1, curso.getNrc());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, curso.getNombre());
            ps.setString(3, curso.getDescripcion());
            if (curso.getIdHorario() != null) {
                ps.setInt(4, curso.getIdHorario());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar el curso; no se afectaron filas.");
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar el curso: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Curso curso) throws DAOException {
        if (curso == null || curso.getNrc() == null) {
            throw new DAOException("El curso y su nrc son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            ps.setString(1, curso.getNombre());
            ps.setString(2, curso.getDescripcion());
            if (curso.getIdHorario() != null) {
                ps.setInt(3, curso.getIdHorario());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, curso.getNrc());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un curso con el nrc: " + curso.getNrc());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el curso: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(Integer nrc) throws DAOException {
        if (nrc == null) {
            throw new DAOException("El nrc no puede ser nulo para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, nrc);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un curso con el nrc: " + nrc);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el curso: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Curso buscarPorNrc(Integer nrc) throws DAOException {
        if (nrc == null) {
            throw new DAOException("El nrc no puede ser nulo para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_NRC)) {

            ps.setInt(1, nrc);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCurso(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar el curso por nrc: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Curso> buscarPorHorario(Integer idHorario) throws DAOException {
        if (idHorario == null) {
            throw new DAOException("El idHorario no puede ser nulo para buscar.");
        }
        List<Curso> cursos = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_HORARIO)) {

            ps.setInt(1, idHorario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cursos.add(mapearCurso(rs));
                }
                return cursos;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar cursos por horario: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Curso> listarTodos() throws DAOException {
        List<Curso> cursos = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cursos.add(mapearCurso(rs));
            }
            return cursos;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar los cursos: " + ex.getMessage(), ex);
        }
    }

    private Curso mapearCurso(ResultSet rs) throws SQLException {
        Curso curso = new Curso();
        curso.setNrc(rs.getInt("nrc"));
        curso.setNombre(rs.getString("nombre"));
        curso.setDescripcion(rs.getString("descripcion"));
        curso.setIdHorario(rs.getInt("idHorario"));
        return curso;
    }
}
