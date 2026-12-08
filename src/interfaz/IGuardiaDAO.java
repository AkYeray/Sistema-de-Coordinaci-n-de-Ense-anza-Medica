package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Guardia;

public interface IGuardiaDAO {
    boolean registrar(Guardia guardia)
            throws DAOException;

    boolean existeGuardiaConNombre(String nombre)
            throws DAOException;

    List<Guardia> buscarPorNombre(String nombre)
            throws DAOException;

    boolean existeOtraGuardiaConNombre(String nombre, Integer idGuardia)
            throws DAOException;

    boolean actualizar(Guardia guardia)
            throws DAOException;
}