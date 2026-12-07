/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.IAreaDAO;
import java.util.List;
import modelo.pojo.Area;
import utilidades.ValidadorCampos;

/**
 * Autor: Hernandez Rivera Jhonatan Yeray
 * Fecha creación: 05/12/2026
 * Descripción: clase intermedia de la clase AreaDAO y su determinados 
 *  Controllers
 */
public class ServicioArea {
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;

    private final IAreaDAO accesoDatosArea;

    public ServicioArea(IAreaDAO accesoDatosArea) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosArea, "accesoDatosArea");
        this.accesoDatosArea = accesoDatosArea;
    }

    public boolean registrarArea(Area area) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(area, "area");

        String nombreNormalizado = ValidadorCampos.normalizarTexto(area.getNombre());
        String descripcionNormalizada = ValidadorCampos.normalizarTexto(area.getDescripcion());

        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado, LONGITUD_MAXIMA_NOMBRE, "nombre del área");
        ValidadorCampos.exigirLongitudMaxima(descripcionNormalizada, LONGITUD_MAXIMA_DESCRIPCION, "descripción");

        area.setNombre(nombreNormalizado);
        area.setDescripcion(descripcionNormalizada.isEmpty() ? null : descripcionNormalizada);

        return accesoDatosArea.registrar(area);
    }
    
    public List<Area> obtenerTodasLasAreas() throws DAOException {
        return accesoDatosArea.obtenerTodasLasAreas();
    }
}
