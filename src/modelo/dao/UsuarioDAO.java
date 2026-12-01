package modelo.dao;

import excepciones.DAOException;
import interfaz.IUsuarioDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import modelo.ConexionBaseDatos;
import modelo.pojo.Usuario;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 01/12/2026
 * Descripción: Acceso a los datos de los usuarios en la base de datos.
 */
public class UsuarioDAO implements IUsuarioDAO {

    private static final String MENSAJE_ERROR_CONSULTA =
            "No fue posible consultar la base de datos.";
    private static final String SQL_INSERTAR =
            "INSERT INTO Usuario (username, password, tipoUsuario, "
            + "matricula, idTutor) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_MODIFICAR =
            "UPDATE Usuario SET username = ?, password = ?, "
            + "tipoUsuario = ?, matricula = ?, idTutor = ? "
            + "WHERE idUsuario = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM Usuario WHERE idUsuario = ?";

    @Override
    public void insertar(Usuario usuario) throws DAOException {
        if (usuario == null) {
            throw new DAOException("El usuario no puede ser nulo.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(
                        SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(sentencia, usuario);
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se pudo insertar el usuario; "
                        + "no se afectaron filas.");
            }
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    usuario.setIdUsuario(llaves.getInt(1));
                }
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al insertar el usuario: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    @Override
    public void actualizar(Usuario usuario) throws DAOException {
        if (usuario == null || usuario.getIdUsuario() == null) {
            throw new DAOException("El usuario y su idUsuario son "
                    + "obligatorios para actualizar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_MODIFICAR)) {
            asignarParametros(sentencia, usuario);
            sentencia.setInt(6, usuario.getIdUsuario());
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un usuario con el "
                        + "idUsuario: " + usuario.getIdUsuario());
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al actualizar el usuario: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    @Override
    public void eliminar(Integer idUsuario) throws DAOException {
        if (idUsuario == null) {
            throw new DAOException("El idUsuario no puede ser nulo para "
                    + "eliminar.");
        }
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idUsuario);
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0) {
                throw new DAOException("No se encontró un usuario con el "
                        + "idUsuario: " + idUsuario);
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al eliminar el usuario: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    @Override
    public Usuario buscarPorCredenciales(String username,
            String passwordCifrado) throws DAOException {
        String consulta = "SELECT idUsuario, username, tipoUsuario, "
                + "matricula, idTutor FROM Usuario "
                + "WHERE username = ? AND password = ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(consulta)) {
            sentencia.setString(1, username);
            sentencia.setString(2, passwordCifrado);
            try (ResultSet resultado = sentencia.executeQuery()) {
                Usuario usuario = null;
                if (resultado.next()) {
                    usuario = convertirUsuario(resultado);
                }
                return usuario;
            }
        } catch (SQLException excepcion) {
            throw new DAOException(MENSAJE_ERROR_CONSULTA, excepcion);
        }
    }

    @Override
    public boolean estaActivo(Integer idUsuario) throws DAOException {
        String consulta = "SELECT COALESCE(p.estatus, TRUE) AS activo "
                + "FROM Usuario u "
                + "LEFT JOIN Personal p ON p.id_tutor = u.idTutor "
                + "WHERE u.idUsuario = ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getBoolean("activo");
            }
        } catch (SQLException excepcion) {
            throw new DAOException(MENSAJE_ERROR_CONSULTA, excepcion);
        }
    }

    @Override
    public String obtenerNombreCompleto(Integer idUsuario)
            throws DAOException {
        String consulta = "SELECT COALESCE("
                + "CONCAT(e.nombre, ' ', e.apellidos), p.nombre, u.username) "
                + "AS nombreCompleto "
                + "FROM Usuario u "
                + "LEFT JOIN Estudiante e ON e.matricula = u.matricula "
                + "LEFT JOIN Personal p ON p.id_tutor = u.idTutor "
                + "WHERE u.idUsuario = ?";
        try (Connection conexion = ConexionBaseDatos.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new DAOException("El usuario ya no existe.");
                }
                return resultado.getString("nombreCompleto");
            }
        } catch (SQLException excepcion) {
            throw new DAOException(MENSAJE_ERROR_CONSULTA, excepcion);
        }
    }

    private void asignarParametros(PreparedStatement sentencia,
            Usuario usuario) throws SQLException {
        sentencia.setString(1, usuario.getUsername());
        sentencia.setString(2, usuario.getPassword());
        sentencia.setString(3, usuario.getTipoUsuario());
        if (usuario.getMatricula() != null
                && !usuario.getMatricula().trim().isEmpty()) {
            sentencia.setString(4, usuario.getMatricula().trim());
        } else {
            sentencia.setNull(4, Types.VARCHAR);
        }
        if (usuario.getIdTutor() != null) {
            sentencia.setInt(5, usuario.getIdTutor());
        } else {
            sentencia.setNull(5, Types.INTEGER);
        }
    }

    private Usuario convertirUsuario(ResultSet resultado)
            throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("idUsuario"));
        usuario.setUsername(resultado.getString("username"));
        usuario.setTipoUsuario(resultado.getString("tipoUsuario"));
        usuario.setMatricula(resultado.getString("matricula"));
        // getInt devolvería 0 cuando la columna es nula
        usuario.setIdTutor((Integer) resultado.getObject("idTutor"));
        return usuario;
    }
}
