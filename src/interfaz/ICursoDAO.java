/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Curso;

/**
 *
 * @author akyer
 */
public interface ICursoDAO {
    boolean registrar(Curso curso) throws DAOException;

    void eliminar(Integer nrc) throws DAOException;

    Curso buscarPorNrc(Integer nrc)
            throws DAOException;

    List<Curso> obtenerTodosLosCursos() throws DAOException;

    /**
     * Busca los cursos activos cuyo nombre contiene el texto indicado.
     *
     * @param nombre texto a buscar en el nombre del curso
     * @return los cursos activos encontrados, con su horario
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Curso> buscarCursosActivosPorNombre(String nombre)
            throws DAOException;

    /**
     * Da de baja un curso de forma lógica, conservando su historial.
     *
     * @param nrc número de registro del curso
     * @return false si el curso no existe o ya estaba dado de baja
     * @throws DAOException si no es posible actualizar la base de datos
     */
    boolean darDeBaja(Integer nrc) throws DAOException;

    /**
     * Busca los cursos activos con al menos una inscripción cuyo periodo
     * ya concluyó.
     *
     * @param nombre texto a buscar en el nombre del curso
     * @return los cursos concluidos encontrados, con su horario
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Curso> buscarCursosConcluidosPorNombre(String nombre)
            throws DAOException;
}
