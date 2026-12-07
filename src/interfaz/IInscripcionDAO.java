/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Inscripcion;

/**
 *
 * @author akyer
 */
public interface IInscripcionDAO {
    boolean registrar(Inscripcion inscripcion)
            throws DAOException;

    /**
     * Obtiene las inscripciones concluidas de un curso con los datos del
     * estudiante.
     *
     * @param nrc número de registro del curso
     * @return las inscripciones cuyo periodo ya terminó
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Inscripcion> obtenerInscripcionesConcluidasPorCurso(Integer nrc)
            throws DAOException;

    /**
     * Indica si la inscripción ya tiene una calificación registrada.
     *
     * @param matricula matrícula del estudiante
     * @param nrc número de registro del curso
     * @return true si ya fue calificada
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean tieneCalificacion(String matricula, Integer nrc)
            throws DAOException;

    /**
     * Registra la calificación y el año de residencia de una inscripción
     * que aún no tiene calificación.
     *
     * @param inscripcion inscripción con la calificación capturada
     * @return false si la inscripción ya estaba calificada
     * @throws DAOException si no es posible actualizar la base de datos
     */
    boolean registrarCalificacion(Inscripcion inscripcion)
            throws DAOException;

    /**
     * Obtiene las inscripciones del estudiante con su curso, horario y
     * estado de constancia, incluidas las de cursos dados de baja.
     *
     * @param matricula matrícula del estudiante
     * @return las inscripciones del estudiante, de la más reciente a la
     * más antigua
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Inscripcion> obtenerInscripcionesPorEstudiante(String matricula)
            throws DAOException;

    /**
     * Marca la solicitud de revisión de una calificación registrada que aún
     * no tenía solicitud.
     *
     * @param matricula matrícula del estudiante
     * @param nrc número de registro del curso
     * @return false si no hay calificación o ya se había solicitado
     * @throws DAOException si no es posible actualizar la base de datos
     */
    boolean solicitarRevision(String matricula, Integer nrc)
            throws DAOException;
}
