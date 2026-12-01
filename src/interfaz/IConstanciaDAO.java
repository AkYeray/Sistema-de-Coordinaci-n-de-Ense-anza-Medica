/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Constancia;

/**
 *
 * @author akyer
 */
public interface IConstanciaDAO {
    void insertar(Constancia constancia)
            throws DAOException;

    void actualizar(Constancia constancia)
            throws DAOException;

    void eliminar(Integer idConstancia)
            throws DAOException;

    Constancia buscarPorId(Integer idConstancia)
            throws DAOException;

    Constancia buscarPorInscripcion(
            String matricula,
            Integer nrc)
            throws DAOException;

    List<Constancia> listarTodos()
            throws DAOException;
}
