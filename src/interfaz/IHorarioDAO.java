/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Horario;

/**
 *
 * @author akyer
 */
public interface IHorarioDAO {
    void insertar(Horario horario) throws DAOException;

    void actualizar(Horario horario) throws DAOException;

    void eliminar(Integer idHorario) throws DAOException;

    Horario buscarPorId(Integer idHorario)
            throws DAOException;

    List<Horario> buscarPorDia(Integer dia)
            throws DAOException;

    List<Horario> listarTodos()
            throws DAOException;
}
