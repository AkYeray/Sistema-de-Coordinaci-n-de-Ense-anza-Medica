package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Estudiante;

public interface IEstudianteDAO {

    boolean registrar(Estudiante estudiante, String contrasenaCifrada)
            throws DAOException;

    boolean buscarPorMatricula(String matricula) throws DAOException;

    Estudiante obtenerEstudiantePorMatricula(String matricula) 
            throws DAOException;
    
    boolean actualizar(Estudiante estudiante) throws DAOException;
    
    List<Estudiante> obtenerTodosLosEstudiantes() throws DAOException;

    List<Estudiante> buscarPorMatriculaONombre(String criterio)
            throws DAOException;
    
    boolean asignarArea(String matricula, int identificadorArea)
            throws DAOException;

    boolean asignarTutor(String matricula, int identificadorTutor)
            throws DAOException;
}

