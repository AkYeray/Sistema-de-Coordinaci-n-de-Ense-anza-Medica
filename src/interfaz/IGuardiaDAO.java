/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import modelo.pojo.Guardia;

/**
 *
 * @author akyer
 */
public interface IGuardiaDAO {
    /**
     * Registra una nueva guardia.
     *
     * @param guardia guardia con nombre y descripción
     * @return false si ya existe una guardia con ese nombre
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrar(Guardia guardia)
            throws DAOException;

    /**
     * Indica si ya hay una guardia registrada con el nombre dado.
     *
     * @param nombre nombre de la guardia
     * @return true si el nombre ya está en uso
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeGuardiaConNombre(String nombre)
            throws DAOException;
}