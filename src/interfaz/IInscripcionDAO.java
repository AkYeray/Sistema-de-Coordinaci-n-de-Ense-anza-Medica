/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Inscripcion;

/**
 *
 * @author akyer
 */
public interface IInscripcionDAO {
    boolean registrar(Inscripcion inscripcion)
            throws DAOException;
}
