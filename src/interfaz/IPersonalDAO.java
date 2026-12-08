package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Personal;

public interface IPersonalDAO {
    boolean existeCorreo(String correo) throws DAOException;

    boolean registrar(Personal personal, String contrasenaCifrada)
            throws DAOException;

    List<Personal> buscarPorNombreOCorreo(String criterio)
            throws DAOException;

    boolean existeOtroCorreo(String correo, Integer idPersonal)
            throws DAOException;

    boolean actualizar(Personal personal, String correoAnterior)
            throws DAOException;

    List<Personal> obtenerTutoresActivos() throws DAOException;
}
