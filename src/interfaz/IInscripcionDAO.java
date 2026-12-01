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
    void insertar(Inscripcion inscripcion)
            throws DAOException;

    void actualizar(Inscripcion inscripcion)
            throws DAOException;

    void eliminar(String matricula, Integer nrc)
            throws DAOException;

    Inscripcion buscar(String matricula, Integer nrc)
            throws DAOException;

    List<Inscripcion> buscarPorMatricula(String matricula)
            throws DAOException;

    List<Inscripcion> buscarPorCurso(Integer nrc)
            throws DAOException;

    List<Inscripcion> listarTodos()
            throws DAOException;
}
