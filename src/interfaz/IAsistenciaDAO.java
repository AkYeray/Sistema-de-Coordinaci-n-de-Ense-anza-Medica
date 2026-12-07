package interfaz;

import excepciones.DAOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import modelo.pojo.Asistencia;

public interface IAsistenciaDAO {

    boolean registrarEntrada(Asistencia asistencia) throws DAOException;
    
    boolean registrarSalida(int identificadorAsistencia,
            LocalDateTime fechaHoraSalida) throws DAOException;

    boolean tieneInscripcionRegistrada(String matriculaEstudiante) 
            throws DAOException;

    Integer obtenerNumeroRegistroCursoInscrito(String matriculaEstudiante)
            throws DAOException;

    Asistencia obtenerAsistenciaAbiertaPorMatricula(String matriculaEstudiante)
            throws DAOException;
}

