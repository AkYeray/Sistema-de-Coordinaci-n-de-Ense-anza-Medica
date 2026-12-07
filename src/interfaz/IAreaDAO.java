/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Area;

/**
 *
 * @author akyer
 */
public interface IAreaDAO {
    boolean registrar (Area area) throws DAOException;

    Area buscarPorId(Integer idArea)
            throws DAOException;

    Area buscarPorNombre(String nombre)
            throws DAOException;

    List<Area> obtenerTodasLasAreas()
            throws DAOException;
}
