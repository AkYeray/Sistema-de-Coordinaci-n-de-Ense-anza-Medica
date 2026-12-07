/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaz;

import excepciones.DAOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import modelo.pojo.Asistencia;

/**
 *
 * @author akyer
 */
public interface IAsistenciaDAO {

    boolean registrarEntrada(Asistencia asistencia) throws DAOException;
    
    boolean registrarSalida(int identificadorAsistencia,
            LocalDateTime fechaHoraSalida) throws DAOException;

    boolean tieneInscripcionRegistrada(String matriculaEstudiante) 
            throws DAOException;

    Integer obtenerNumeroRegistroCursoInscrito(String matriculaEstudiante)
            throws DAOException;

    Asistencia obtenerAsistenciaAbiertaPorMatricula(String matriculaEstudiante)
            throws DAOException;
}

