package servicio;

import excepciones.DAOException;
import interfaz.IInscripcionDAO;
import java.time.LocalDate;
import java.util.List;
import modelo.pojo.Inscripcion;
import utilidades.ValidadorCampos;

public class ServicioInscripcion {
    private static final float CALIFICACION_MINIMA = 0f;
    private static final float CALIFICACION_MAXIMA = 10f;
    private static final int ANIO_RESIDENCIA_MINIMO = 1;
    private static final int ANIO_RESIDENCIA_MAXIMO = 4;
    public static final String ESTADO_INSCRITO = "Inscrito";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_CONCLUIDO = "Concluido";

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
        if (accesoDatosInscripcion.estaInscrito(matriculaNormalizada,
                inscripcion.getNrcCurso())) {
            throw new IllegalArgumentException(
                    "El estudiante ya está inscrito en este curso.");
        }
        return accesoDatosInscripcion.registrar(inscripcion);
    }

    public List<Inscripcion> obtenerEstudiantesInscritos(Integer nrc)
            throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(nrc, "nrc");
        return accesoDatosInscripcion.obtenerInscripcionesConcluidasPorCurso(
                nrc);
    }

    public List<Inscripcion> consultarCursosDeEstudiante(String matricula)
            throws DAOException {
        String matriculaNormalizada =
                ValidadorCampos.normalizarTexto(matricula);
        ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada,
                "matrícula");
        return accesoDatosInscripcion.obtenerInscripcionesPorEstudiante(
                matriculaNormalizada);
    }

    public static String calcularEstado(Inscripcion inscripcion) {
        LocalDate hoy = LocalDate.now();
        if (inscripcion.getFechaFin().isBefore(hoy)) {
            return ESTADO_CONCLUIDO;
        }
        if (inscripcion.getFechaInicio().isAfter(hoy)) {
            return ESTADO_INSCRITO;
        }
        return ESTADO_EN_PROCESO;
    }

    public void solicitarRevisionCalificacion(Inscripcion inscripcion)
            throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(inscripcion, "inscripcion");
        if (inscripcion.getCalificacion() == null) {
            throw new IllegalArgumentException(
                    "El curso aún no tiene calificación registrada.");
        }
        if (Boolean.TRUE.equals(inscripcion.getRevisionSolicitada())
                || !accesoDatosInscripcion.solicitarRevision(
                        inscripcion.getMatriculaEstudiante(),
                        inscripcion.getNrcCurso())) {
            throw new IllegalArgumentException(
                    "Ya solicitaste la revisión de esta calificación.");
        }
        inscripcion.setRevisionSolicitada(true);
    }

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

    public boolean registrarCalificacion(Inscripcion inscripcion)
            throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(inscripcion, "inscripcion");
        Float calificacion = inscripcion.getCalificacion();
        Integer anioResidencia = inscripcion.getAnioResidencia();
        if (calificacion == null || anioResidencia == null) {
            throw new IllegalArgumentException(
                    "Complete todos los campos obligatorios");
        }
        if (calificacion.isNaN() || calificacion < CALIFICACION_MINIMA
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
