   /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.ICursoDAO;
import java.util.List;
import modelo.pojo.Curso;
import utilidades.ValidadorCampos;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 05/12/2026
 *  Descripcion: clase intermedia de la clase CursoDAO y su determinados 
 *  Controllers
 */
public class ServicioCurso {
    private static final int VALOR_MINIMO_NRC = 1;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;

    private final ICursoDAO accesoDatosCurso;

    public ServicioCurso(ICursoDAO accesoDatosCurso) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosCurso, "accesoDatosEstudiante");
        this.accesoDatosCurso = accesoDatosCurso;
    }

    public boolean registrarCurso(Curso curso) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(curso, "curso");

        if (curso.getNrc() < VALOR_MINIMO_NRC) {
            throw new IllegalArgumentException("El NRC del curso debe ser un número entero positivo.");
        }

        String nombreNormalizado = ValidadorCampos.normalizarTexto(curso.getNombre());
        String descripcionNormalizada = ValidadorCampos.normalizarTexto(curso.getDescripcion());

        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado, LONGITUD_MAXIMA_NOMBRE, "nombre del curso");
        ValidadorCampos.exigirLongitudMaxima(descripcionNormalizada, LONGITUD_MAXIMA_DESCRIPCION, "descripción");

        curso.setNombre(nombreNormalizado);
        curso.setDescripcion(descripcionNormalizada.isEmpty() ? null : descripcionNormalizada);

        return accesoDatosCurso.registrar(curso);
    }
    
    public List<Curso> obtenerTodosLosCursos() throws DAOException {
        return accesoDatosCurso.obtenerTodosLosCursos();
    }
}
