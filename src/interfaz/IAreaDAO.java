package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Area;

public interface IAreaDAO {
    boolean registrar (Area area) throws DAOException;

    Area buscarPorId(Integer idArea)
            throws DAOException;

    Area buscarPorNombre(String nombre)
            throws DAOException;

    List<Area> obtenerTodasLasAreas()
            throws DAOException;
}
