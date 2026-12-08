package interfaz;

import excepciones.DAOException;
import modelo.pojo.Usuario;

public interface IUsuarioDAO {

    Usuario buscarPorCredenciales(String username, String passwordCifrado)
            throws DAOException;

    boolean estaActivo(Integer idUsuario) throws DAOException;

    String obtenerNombreCompleto(Integer idUsuario) throws DAOException;
}
