/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IEstudianteDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.ConexionBaseDatos;
import modelo.pojo.Estudiante;

/**
 *
 * @author akyer
 */
public class EstudianteDAO implements IEstudianteDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO Estudiante (matricula, nombre, apellidos, id_tutor) VALUES (?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Estudiante SET nombre = ?, apellidos = ?, id_tutor = ? WHERE matricula = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Estudiante WHERE matricula = ?";
    private static final String SQL_SELECCIONAR_POR_MATRICULA =
            "SELECT matricula, nombre, apellidos, id_tutor FROM Estudiante WHERE matricula = ?";
    private static final String SQL_SELECCIONAR_POR_TUTOR =
            "SELECT matricula, nombre, apellidos, id_tutor FROM Estudiante "
            + "WHERE id_tutor = ? ORDER BY apellidos ASC, nombre ASC";
    private static final String SQL_SELECCIONAR_TODO =
            "SELECT matricula, nombre, apellidos, id_tutor FROM Estudiante "
            + "ORDER BY apellidos ASC, nombre ASC";

    @Override
    public void insertar(Estudiante estudiante) throws DAOException {
        if (estudiante == null) {
            throw new DAOException("El estudiante no puede ser nulo.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, estudiante.getMatricula());
            ps.setString(2, estudiante.getNombre());
            ps.setString(3, estudiante.getApellidos());
            asignarIdTutor(ps, 4, estudiante.getIdTutor());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar el estudiante; no se afectaron filas.");
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al insertar el estudiante: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Estudiante estudiante) throws DAOException {
        if (estudiante == null || estudiante.getMatricula() == null || estudiante.getMatricula().trim().isEmpty()) {
            throw new DAOException("El estudiante y su matrícula son obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {

            ps.setString(1, estudiante.getNombre());
            ps.setString(2, estudiante.getApellidos());
            asignarIdTutor(ps, 3, estudiante.getIdTutor());
            ps.setString(4, estudiante.getMatricula().trim());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un estudiante con la matrícula: " + estudiante.getMatricula());
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al actualizar el estudiante: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(String matricula) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {

            ps.setString(1, matricula.trim());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un estudiante con la matrícula: " + matricula);
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al eliminar el estudiante: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Estudiante buscarPorMatricula(String matricula) throws DAOException {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede ser nula o vacía para buscar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_MATRICULA)) {

            ps.setString(1, matricula.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEstudiante(rs);
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar el estudiante por matrícula: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Estudiante> buscarPorTutor(Integer idTutor) throws DAOException {
        if (idTutor == null) {
            throw new DAOException("El idTutor no puede ser nulo para buscar.");
        }
        List<Estudiante> estudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_POR_TUTOR)) {

            ps.setInt(1, idTutor);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estudiantes.add(mapearEstudiante(rs));
                }
                return estudiantes;
            }
        } catch (SQLException ex) {
            throw new DAOException("Error al buscar estudiantes por tutor: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Estudiante> listarTodos() throws DAOException {
        List<Estudiante> estudiantes = new ArrayList<>();
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECCIONAR_TODO);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                estudiantes.add(mapearEstudiante(rs));
            }
            return estudiantes;
        } catch (SQLException ex) {
            throw new DAOException("Error al listar los estudiantes: " + ex.getMessage(), ex);
        }
    }

    private void asignarIdTutor(PreparedStatement ps, int indice, Integer idTutor) throws SQLException {
        if (idTutor != null) {
            ps.setInt(indice, idTutor);
        } else {
            ps.setNull(indice, Types.INTEGER);
        }
    }

    private Estudiante mapearEstudiante(ResultSet rs) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setMatricula(rs.getString("matricula"));
        estudiante.setNombre(rs.getString("nombre"));
        estudiante.setApellidos(rs.getString("apellidos"));

        int idTutor = rs.getInt("id_tutor");
        estudiante.setIdTutor(rs.wasNull() ? null : idTutor);
        return estudiante;
    }
}
