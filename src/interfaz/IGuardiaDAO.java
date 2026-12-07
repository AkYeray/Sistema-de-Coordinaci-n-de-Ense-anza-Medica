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

    /**
     * Busca las guardias cuyo nombre contiene el texto dado.
     *
     * @param nombre texto a buscar en el nombre de la guardia
     * @return las guardias encontradas, ordenadas por nombre
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Guardia> buscarPorNombre(String nombre)
            throws DAOException;

    /**
     * Indica si otra guardia, distinta a la indicada, ya usa el nombre.
     *
     * @param nombre nombre de la guardia
     * @param idGuardia identificador de la guardia que se está editando
     * @return true si el nombre lo usa otra guardia
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeOtraGuardiaConNombre(String nombre, Integer idGuardia)
            throws DAOException;

    /**
     * Actualiza el nombre y la descripción de una guardia.
     *
     * @param guardia guardia con los datos modificados
     * @return false si otra guardia ya usa el nombre
     * @throws DAOException si no es posible actualizar la base de datos
     */
    boolean actualizar(Guardia guardia)
            throws DAOException;
}