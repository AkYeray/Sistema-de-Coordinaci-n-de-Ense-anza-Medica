/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Practica;

/**
 *
 * @author akyer
 */
public interface IPracticaDAO {
        void insertar(Practica practica)
            throws DAOException;

    void actualizar(Practica practica)
            throws DAOException;

    void eliminar(Integer idPractica)
            throws DAOException;

    Practica buscarPorId(Integer idPractica)
            throws DAOException;

    List<Practica> buscarPorEstudiante(String matricula)
            throws DAOException;

    List<Practica> buscarPorArea(Integer idArea)
            throws DAOException;

    List<Practica> listarTodos()
            throws DAOException;
}
