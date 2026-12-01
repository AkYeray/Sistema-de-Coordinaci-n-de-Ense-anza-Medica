/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.time.LocalDate;
import java.util.List;
import modelo.pojo.Asistencia;

/**
 *
 * @author akyer
 */
public interface IAsistenciaDAO {
        void insertar(Asistencia asistencia)
            throws DAOException;

    void actualizar(Asistencia asistencia)
            throws DAOException;

    void eliminar(Integer idAsistencia)
            throws DAOException;

    Asistencia buscarPorId(Integer idAsistencia)
            throws DAOException;

    List<Asistencia> buscarPorMatricula(String matricula)
            throws DAOException;

    List<Asistencia> buscarPorFecha(LocalDate fecha)
            throws DAOException;

    List<Asistencia> listarTodos()
            throws DAOException;
}

