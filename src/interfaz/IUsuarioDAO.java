package interfaz;

import excepciones.DAOException;
import modelo.pojo.Usuario;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 01/12/2026
 * Descripción: Contrato de las consultas de usuarios que requiere el inicio
 * de sesión.
 */
public interface IUsuarioDAO {

    void insertar(Usuario usuario) throws DAOException;

    void actualizar(Usuario usuario) throws DAOException;

    void eliminar(Integer idUsuario) throws DAOException;

    /**
     * Busca al usuario que coincide con las credenciales.
     *
     * @param username nombre de usuario
     * @param passwordCifrado contraseña cifrada con SHA-256
     * @return el usuario encontrado, o null si las credenciales no coinciden
     * @throws DAOException si no es posible consultar la base de datos
     */
    Usuario buscarPorCredenciales(String username, String passwordCifrado)
            throws DAOException;

    /**
     * Indica si el usuario puede acceder al sistema.
     *
     * @param idUsuario identificador del usuario
     * @return false si pertenece a personal dado de baja
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean estaActivo(Integer idUsuario) throws DAOException;

    /**
     * Obtiene el nombre de la persona a la que pertenece el usuario.
     *
     * @param idUsuario identificador del usuario
     * @return el nombre de la persona, o el nombre de usuario si no tiene
     * una persona asociada
     * @throws DAOException si no es posible consultar la base de datos
     */
    String obtenerNombreCompleto(Integer idUsuario) throws DAOException;
}
