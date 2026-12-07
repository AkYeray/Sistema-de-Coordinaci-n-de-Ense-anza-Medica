/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IAreaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.pojo.Area;

/**
 * Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 05/12/2026
 *  Descripcion: clase que integra las consultas a la base de datos de
 *  Area
 */
public class AreaDAO implements IAreaDAO{

    private static final String CONSULTA_INSERTAR_AREA =
            "INSERT INTO Area (nombre, descripcion) VALUES (?, ?)";
    
    private static final String CONSULTA_OBTENER_TODAS_AREAS =
            "SELECT id_area, nombre, descripcion FROM Area ORDER BY nombre";

    private final Connection conexion;

    public AreaDAO(Connection conexion) {
        this.conexion = conexion;
    }
    
    @Override
    public boolean registrar(Area area) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_INSERTAR_AREA)) {
            sentenciaPreparada.setString(1, area.getNombre());

            if (area.getDescripcion() != null && !area.getDescripcion().isEmpty()) {
                sentenciaPreparada.setString(2, area.getDescripcion());
            } else {
                sentenciaPreparada.setNull(2, Types.VARCHAR);
            }

            int filasInsertadas = sentenciaPreparada.executeUpdate();
            return filasInsertadas > 0;

        } catch (SQLException excepcion) {
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "Ya existe un área registrada con esos datos o se violó una restricción de integridad.",
                        excepcion
                );
            }
            throw new DAOException("Error al registrar el área en la base de datos.", excepcion);
        }
    }

    @Override
    public List<Area> obtenerTodasLasAreas() throws DAOException {
        List<Area> listaAreas = new ArrayList<>();

        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_OBTENER_TODAS_AREAS);
             ResultSet conjuntoResultados = sentenciaPreparada.executeQuery()) {

            while (conjuntoResultados.next()) {
                Area area = new Area();
                area.setIdArea(conjuntoResultados.getInt("id_area"));
                area.setNombre(conjuntoResultados.getString("nombre"));
                area.setDescripcion(conjuntoResultados.getString("descripcion"));
                listaAreas.add(area);
            }

            return listaAreas;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al consultar el listado de áreas.", excepcion);
        }
    }
    
    @Override
    public Area buscarPorId(Integer idArea) throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Area buscarPorNombre(String nombre) throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    
    
}
