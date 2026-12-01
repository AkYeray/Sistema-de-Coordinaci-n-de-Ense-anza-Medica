/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Guardia;

/**
 *
 * @author akyer
 */
public interface IGuardiaDAO {
    void insertar(Guardia guardia)
            throws DAOException;

    void actualizar(Guardia guardia)
            throws DAOException;

    void eliminar(Integer idGuardia)
            throws DAOException;

    Guardia buscarPorId(Integer idGuardia)
            throws DAOException;

    List<Guardia> buscarPorEstudiante(String matricula)
            throws DAOException;

    List<Guardia> buscarPorArea(Integer idArea)
            throws DAOException;

    List<Guardia> listarTodos()
            throws DAOException;
}
