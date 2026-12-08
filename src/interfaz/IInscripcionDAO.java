package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Inscripcion;

public interface IInscripcionDAO {
    boolean registrar(Inscripcion inscripcion)
            throws DAOException;

    boolean estaInscrito(String matricula, Integer nrc)
            throws DAOException;

    List<Inscripcion> obtenerInscripcionesConcluidasPorCurso(Integer nrc)
            throws DAOException;

    boolean tieneCalificacion(String matricula, Integer nrc)
            throws DAOException;

    boolean registrarCalificacion(Inscripcion inscripcion)
            throws DAOException;

    List<Inscripcion> obtenerInscripcionesPorEstudiante(String matricula)
            throws DAOException;

    boolean solicitarRevision(String matricula, Integer nrc)
            throws DAOException;
}
