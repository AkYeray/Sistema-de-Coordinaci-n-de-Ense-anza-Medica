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
    void insertar(Curso curso) throws DAOException;

    void actualizar(Curso curso) throws DAOException;

    void eliminar(Integer nrc) throws DAOException;

    Curso buscarPorNrc(Integer nrc)
            throws DAOException;

    List<Curso> buscarPorHorario(Integer idHorario)
            throws DAOException;

    List<Curso> listarTodos()
            throws DAOException;
}
