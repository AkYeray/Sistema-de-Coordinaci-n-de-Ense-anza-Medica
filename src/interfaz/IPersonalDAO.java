/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Personal;

/**
 *
 * @author akyer
 */
public interface IPersonalDAO {
    void insertar(Personal personal) throws DAOException;

    void actualizar(Personal personal) throws DAOException;

    void eliminar(Integer idTutor) throws DAOException;

    Personal buscarPorId(Integer idTutor)
            throws DAOException;

    Personal buscarPorCorreo(String correo)
            throws DAOException;

    List<Personal> buscarPorRol(String rol)
            throws DAOException;

    List<Personal> listarTodos()
            throws DAOException;
}
