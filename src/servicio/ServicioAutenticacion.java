package servicio;

import excepciones.DAOException;
import interfaz.IUsuarioDAO;
import modelo.pojo.Autenticacion;
import modelo.pojo.Usuario;
import utilidades.Utilidades;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 01/12/2026
 * Descripción: Reglas para permitir o negar el inicio de sesión.
 */
public class ServicioAutenticacion {

    private final IUsuarioDAO usuarioDAO;

    public ServicioAutenticacion(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    /**
     * Verifica las credenciales de un usuario.
     *
     * @param username nombre de usuario
     * @param password contraseña sin cifrar
     * @return el resultado del intento de inicio de sesión
     * @throws DAOException si no es posible consultar la base de datos
     */
    public Autenticacion verificarCredenciales(String username,
            String password) throws DAOException {
        String passwordCifrado = Utilidades.generarCifradoSHA256(password);
        Usuario usuario = usuarioDAO.buscarPorCredenciales(username,
                passwordCifrado);
        if (usuario == null) {
            return rechazarAcceso("Usuario o contraseña incorrectos.");
        }
        if (!usuarioDAO.estaActivo(usuario.getIdUsuario())) {
            return rechazarAcceso("Tu cuenta está inactiva. "
                    + "Contacta a un administrador.");
        }
        String nombreCompleto = usuarioDAO.obtenerNombreCompleto(
                usuario.getIdUsuario());
        return new Autenticacion(true, "Bienvenido(a) al sistema.", usuario,
                nombreCompleto);
    }

    private Autenticacion rechazarAcceso(String mensaje) {
        return new Autenticacion(false, mensaje, null, null);
    }
}
