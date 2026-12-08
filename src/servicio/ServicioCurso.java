package servicio;

import excepciones.DAOException;
import interfaz.ICursoDAO;
import java.util.List;
import modelo.pojo.Curso;
import modelo.pojo.Horario;
import utilidades.ValidadorCampos;

public class ServicioCurso {
    public static final int DIGITOS_MAXIMOS_NRC = 5;
    private static final int VALOR_MINIMO_NRC = 1;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final int DIA_MINIMO = 1;
    private static final int DIA_MAXIMO = 7;

    private final ICursoDAO accesoDatosCurso;

    public ServicioCurso(ICursoDAO accesoDatosCurso) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosCurso, "accesoDatosEstudiante");
        this.accesoDatosCurso = accesoDatosCurso;
    }

    public boolean registrarCurso(Curso curso) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(curso, "curso");

        if (curso.getNrc() < VALOR_MINIMO_NRC
                || String.valueOf(curso.getNrc()).length() > DIGITOS_MAXIMOS_NRC) {
            throw new IllegalArgumentException("El NRC del curso debe ser un "
                    + "número entero positivo de máximo "
                    + DIGITOS_MAXIMOS_NRC + " dígitos.");
        }

        String nombreNormalizado = ValidadorCampos.normalizarTexto(curso.getNombre());
        String descripcionNormalizada = ValidadorCampos.normalizarTexto(curso.getDescripcion());

        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado, LONGITUD_MAXIMA_NOMBRE, "nombre del curso");
        ValidadorCampos.exigirLongitudMaxima(descripcionNormalizada, LONGITUD_MAXIMA_DESCRIPCION, "descripción");

        validarHorario(curso.getHorario());

        curso.setNombre(nombreNormalizado);
        curso.setDescripcion(descripcionNormalizada.isEmpty() ? null : descripcionNormalizada);

        return accesoDatosCurso.registrar(curso);
    }
    
    private void validarHorario(Horario horario) {
        ValidadorCampos.exigirObjetoNoNulo(horario, "horario");
        if (horario.getDia() == null || horario.getDia() < DIA_MINIMO
                || horario.getDia() > DIA_MAXIMO) {
            throw new IllegalArgumentException(
                    "Selecciona el día del horario del curso.");
        }
        if (horario.getEntrada() == null || horario.getSalida() == null) {
            throw new IllegalArgumentException(
                    "Selecciona la hora de entrada y la hora de salida.");
        }
        if (!horario.getSalida().isAfter(horario.getEntrada())) {
            throw new IllegalArgumentException(
                    "La hora de salida debe ser posterior a la de entrada.");
        }
    }

    public List<Curso> obtenerTodosLosCursos() throws DAOException {
        return accesoDatosCurso.obtenerTodosLosCursos();
    }

    public List<Curso> buscarCursosActivos(String nombre)
            throws DAOException {
        String nombreNormalizado = ValidadorCampos.normalizarTexto(nombre);
        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado,
                LONGITUD_MAXIMA_NOMBRE, "nombre del curso");
        return accesoDatosCurso.buscarCursosActivosPorNombre(
                nombreNormalizado);
    }

    public List<Curso> buscarCursosConcluidos(String nombre)
            throws DAOException {
        String nombreNormalizado = ValidadorCampos.normalizarTexto(nombre);
        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado,
                LONGITUD_MAXIMA_NOMBRE, "nombre del curso");
        return accesoDatosCurso.buscarCursosConcluidosPorNombre(
                nombreNormalizado);
    }

    public boolean darDeBajaCurso(Curso curso) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(curso, "curso");
        return accesoDatosCurso.darDeBaja(curso.getNrc());
    }
}
