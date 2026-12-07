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

    /**
     * Busca al personal cuyo nombre completo o correo contiene el criterio.
     *
     * @param criterio texto a buscar en el nombre, apellidos o correo
     * @return el personal encontrado, ordenado por apellidos
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Personal> buscarPorNombreOCorreo(String criterio)
            throws DAOException;

    /**
     * Indica si otra persona, distinta a la indicada, ya usa el correo.
     *
     * @param correo correo electrónico
     * @param idPersonal identificador del personal que se está editando
     * @return true si el correo lo usa otra cuenta
     * @throws DAOException si no es posible consultar la base de datos
     */
    boolean existeOtroCorreo(String correo, Integer idPersonal)
            throws DAOException;

    /**
     * Actualiza los datos del personal; si su usuario de acceso era su
     * correo anterior, también lo cambia por el nuevo.
     *
     * @param personal personal con los datos modificados
     * @param correoAnterior correo que tenía antes de la modificación
     * @return false si otra cuenta ya usa el correo
     * @throws DAOException si no es posible actualizar la base de datos
     */
    boolean actualizar(Personal personal, String correoAnterior)
            throws DAOException;

    /**
     * Obtiene el personal activo con rol Tutor.
     *
     * @return los tutores activos, ordenados por apellidos
     * @throws DAOException si no es posible consultar la base de datos
     */
    List<Personal> obtenerTutoresActivos() throws DAOException;
}
