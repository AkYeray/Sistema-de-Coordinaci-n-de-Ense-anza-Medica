/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.IInscripcionDAO;
import java.util.List;
import modelo.pojo.Inscripcion;
import utilidades.ValidadorCampos;

/**
*   Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: clase intermedia de la clase InscripcionDAO y su determinados 
 *  Controllers
 */
public class ServicioInscripcion {
    private static final float CALIFICACION_MINIMA = 0f;
    private static final float CALIFICACION_MAXIMA = 10f;
    private static final int ANIO_RESIDENCIA_MINIMO = 1;
    private static final int ANIO_RESIDENCIA_MAXIMO = 4;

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

    /**
     * Obtiene los estudiantes que concluyeron el curso.
     *
     * @param nrc número de registro del curso
     * @return las inscripciones concluidas con los datos del estudiante
     * @throws DAOException si no es posible consultar la base de datos
     */
    public List<Inscripcion> obtenerEstudiantesInscritos(Integer nrc)
            throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(nrc, "nrc");
        return accesoDatosInscripcion.obtenerInscripcionesConcluidasPorCurso(
                nrc);
    }

    /**
     * Verifica que el estudiante aún no tenga calificación en el curso.
     *
     * @param inscripcion inscripción seleccionada
     * @throws IllegalArgumentException si ya tiene calificación registrada
     * @throws DAOException si no es posible consultar la base de datos
     */
    public void verificarSinCalificacion(Inscripcion inscripcion)
            throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(inscripcion, "inscripcion");
        if (accesoDatosInscripcion.tieneCalificacion(
                inscripcion.getMatriculaEstudiante(),
                inscripcion.getNrcCurso())) {
            throw new IllegalArgumentException("El estudiante ya tiene una "
                    + "calificación registrada en este curso");
        }
    }

    /**
     * Registra la calificación y el año de residencia de la inscripción.
     *
     * @param inscripcion inscripción con los datos capturados
     * @return false si otra persona la calificó antes
     * @throws IllegalArgumentException si faltan datos o no son válidos
     * @throws DAOException si no es posible actualizar la base de datos
     */
    public boolean registrarCalificacion(Inscripcion inscripcion)
            throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(inscripcion, "inscripcion");
        Float calificacion = inscripcion.getCalificacion();
        Integer anioResidencia = inscripcion.getAnioResidencia();
        if (calificacion == null || anioResidencia == null) {
            throw new IllegalArgumentException(
                    "Complete todos los campos obligatorios");
        }
        if (calificacion < CALIFICACION_MINIMA
                || calificacion > CALIFICACION_MAXIMA) {
            throw new IllegalArgumentException("La calificación ingresada "
                    + "no es válida (debe estar entre 0 y 10)");
        }
        if (anioResidencia < ANIO_RESIDENCIA_MINIMO
                || anioResidencia > ANIO_RESIDENCIA_MAXIMO) {
            throw new IllegalArgumentException(
                    "Selecciona un año de residencia válido.");
        }
        return accesoDatosInscripcion.registrarCalificacion(inscripcion);
    }
}
