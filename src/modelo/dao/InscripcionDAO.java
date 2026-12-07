/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IInscripcionDAO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import modelo.pojo.Inscripcion;

/**
 *
 * @author akyer
 */
public class InscripcionDAO implements IInscripcionDAO{

private static final String CONSULTA_INSERTAR_INSCRIPCION =
            "INSERT INTO Inscripcion (matricula, nrc, fecha_inicio, fecha_fin) VALUES (?, ?, ?, ?)";

    private final Connection conexion;

    public InscripcionDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean registrar(Inscripcion inscripcion) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_INSERTAR_INSCRIPCION)) {
            sentenciaPreparada.setString(1, inscripcion.getMatriculaEstudiante());
            sentenciaPreparada.setInt(2, inscripcion.getNrcCurso());
            sentenciaPreparada.setDate(3, Date.valueOf(inscripcion.getFechaInicio()));
            sentenciaPreparada.setDate(4, Date.valueOf(inscripcion.getFechaFin()));

            int filasInsertadas = sentenciaPreparada.executeUpdate();
            return filasInsertadas > 0;

        } catch (SQLException excepcion) {
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "No se pudo asignar el curso: verifique que el estudiante y el curso existan y que no estén ya inscritos.",
                        excepcion
                );
            }
            throw new DAOException("Error al registrar la inscripción en la base de datos.", excepcion);
        }
    }
    
}
