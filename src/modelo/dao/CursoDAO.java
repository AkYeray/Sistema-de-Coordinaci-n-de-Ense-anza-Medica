/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.ICursoDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import modelo.pojo.Curso;

/**
/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: clase que integra las consultas a la base de datos de
 *  Curso
 */
public class CursoDAO implements ICursoDAO{

    private static final String CONSULTA_INSERTAR_CURSO =
            "INSERT INTO Curso (nrc, nombre, descripcion) VALUES (?, ?, ?)";

    private final Connection conexion;

    public CursoDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean registrar(Curso curso) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_INSERTAR_CURSO)) {
            sentenciaPreparada.setInt(1, curso.getNrc());
            sentenciaPreparada.setString(2, curso.getNombre());

            if (curso.getDescripcion() != null && !curso.getDescripcion().isEmpty()) {
                sentenciaPreparada.setString(3, curso.getDescripcion());
            } else {
                sentenciaPreparada.setNull(3, Types.VARCHAR);
            }

            int filasInsertadas = sentenciaPreparada.executeUpdate();
            return filasInsertadas > 0;

        } catch (SQLException excepcion) {
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "Ya existe un curso registrado con ese NRC o se violó una restricción de integridad.",
                        excepcion
                );
            }
            throw new DAOException("Error al registrar el curso en la base de datos.", excepcion);
        }
    }


    @Override
    public void eliminar(Integer nrc) throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Curso buscarPorNrc(Integer nrc) throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public List<Curso> listarTodos() throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
