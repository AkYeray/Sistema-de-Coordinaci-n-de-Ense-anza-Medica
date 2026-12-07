/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Estudiante;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Interfaz para los contratos utilziados en el EstudianteDAO
 */
public interface IEstudianteDAO {

    boolean registrar(Estudiante estudiante) throws DAOException;

    boolean buscarPorMatricula(String matricula) throws DAOException;

    Estudiante obtenerEstudiantePorMatricula(String matricula) 
            throws DAOException;
    
    boolean actualizar(Estudiante estudiante) throws DAOException;
    
    List<Estudiante> obtenerTodosLosEstudiantes() throws DAOException;
    
    boolean asignarArea(String matricula, int identificadorArea)
            throws DAOException;

    boolean asignarTutor(String matricula, int identificadorTutor)
            throws DAOException;
}

