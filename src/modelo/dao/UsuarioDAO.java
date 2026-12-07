package modelo.dao;

import excepciones.DAOException;
import interfaz.IUsuarioDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

    @Override
    public Usuario buscarPorCredenciales(String username,
            String passwordCifrado) throws DAOException {
        String consulta = "SELECT idUsuario, nombreUsuario, tipoUsuario, "
                + "matricula, id_tutor FROM Usuario "
                + "WHERE nombreUsuario = ? AND contrasena = ?";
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
        // La cuenta se bloquea si se desactivó o si el personal fue dado
        // de baja
        String consulta = "SELECT u.activo AND COALESCE(p.estatus, TRUE) "
                + "AS activo "
                + "FROM Usuario u "
                + "LEFT JOIN Personal p ON p.id_tutor = u.id_tutor "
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
                + "CONCAT(e.nombre, ' ', e.apellidos), "
                + "TRIM(CONCAT(p.nombre, ' ', p.apellidos)), "
                + "u.nombreUsuario) "
                + "AS nombreCompleto "
                + "FROM Usuario u "
                + "LEFT JOIN Estudiante e ON e.matricula = u.matricula "
                + "LEFT JOIN Personal p ON p.id_tutor = u.id_tutor "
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

    private Usuario convertirUsuario(ResultSet resultado)
            throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("idUsuario"));
        usuario.setUsername(resultado.getString("nombreUsuario"));
        usuario.setTipoUsuario(resultado.getString("tipoUsuario"));
        usuario.setMatricula(resultado.getString("matricula"));
        // getInt devolvería 0 cuando la columna es nula
        usuario.setIdTutor((Integer) resultado.getObject("id_tutor"));
        return usuario;
    }
}
