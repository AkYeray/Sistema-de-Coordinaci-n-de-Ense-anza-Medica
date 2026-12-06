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

    boolean registrar(Estudiante estudiante) throws DAOException;

    boolean buscarPorMatricula(String matricula) throws DAOException;

}

