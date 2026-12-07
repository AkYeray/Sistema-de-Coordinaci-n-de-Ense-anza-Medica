/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.IInscripcionDAO;
import modelo.pojo.Inscripcion;
import utilidades.ValidadorCampos;

/**
*   Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: clase intermedia de la clase InscripcionDAO y su determinados 
 *  Controllers
 */
public class ServicioInscripcion {
    private final IInscripcionDAO accesoDatosInscripcion;

    public ServicioInscripcion(IInscripcionDAO accesoDatosInscripcion) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosInscripcion, "accesoDatosInscripcion");
        this.accesoDatosInscripcion = accesoDatosInscripcion;
    }

    public boolean asignarCursoAEstudiante(Inscripcion inscripcion) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(inscripcion, "inscripcion");

        String matriculaNormalizada = ValidadorCampos.normalizarTexto(inscripcion.getMatriculaEstudiante());
        ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada, "matrícula");

        ValidadorCampos.exigirRangoFechasValido(
                inscripcion.getFechaInicio(),
                inscripcion.getFechaFin(),
                "fecha de inicio",
                "fecha de fin"
        );

        inscripcion.setMatriculaEstudiante(matriculaNormalizada);
        return accesoDatosInscripcion.registrar(inscripcion);
    }
}
