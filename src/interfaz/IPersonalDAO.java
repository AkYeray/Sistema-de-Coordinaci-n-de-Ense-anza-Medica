/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import modelo.pojo.Personal;

/**
 *
 * @author akyer
 */
public interface IPersonalDAO {
    /**
     * Indica si ya hay personal registrado con el correo dado.
     *
     * @param correo correo electrónico del personal
     * @return true si el correo ya está en uso
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeCorreo(String correo) throws DAOException;

    /**
     * Registra al personal junto con su cuenta de acceso, cuyo nombre de
     * usuario es el correo.
     *
     * @param personal personal con nombre, apellidos, correo y rol
     * @param contrasenaCifrada contraseña temporal ya cifrada
     * @return false si el correo ya estaba registrado
     * @throws DAOException si no es posible guardar en la base de datos
     */
    boolean registrar(Personal personal, String contrasenaCifrada)
            throws DAOException;
}
