package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Curso;

public interface ICursoDAO {
    boolean registrar(Curso curso) throws DAOException;

    void eliminar(Integer nrc) throws DAOException;

    Curso buscarPorNrc(Integer nrc)
            throws DAOException;

    List<Curso> obtenerTodosLosCursos() throws DAOException;

    List<Curso> buscarCursosActivosPorNombre(String nombre)
            throws DAOException;

    boolean darDeBaja(Integer nrc) throws DAOException;

    List<Curso> buscarCursosConcluidosPorNombre(String nombre)
            throws DAOException;
}
