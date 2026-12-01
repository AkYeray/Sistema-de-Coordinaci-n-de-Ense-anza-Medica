/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Estudiante;

/**
 *
 * @author akyer
 */
public interface IEstudianteDAO {

    void insertar(Estudiante estudiante) throws DAOException;

    void actualizar(Estudiante estudiante) throws DAOException;

    void eliminar(String matricula) throws DAOException;

    Estudiante buscarPorMatricula(String matricula) throws DAOException;

    List<Estudiante> buscarPorTutor(Integer idTutor)
            throws DAOException;

    List<Estudiante> listarTodos()
            throws DAOException;
}

