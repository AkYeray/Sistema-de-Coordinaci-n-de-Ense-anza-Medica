   /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.ICursoDAO;
import java.util.List;
import modelo.pojo.Curso;
import modelo.pojo.Horario;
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
    private static final int DIA_MINIMO = 1;
    private static final int DIA_MAXIMO = 7;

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

    /**
     * Busca los cursos activos por nombre para darlos de baja.
     *
     * @param nombre texto capturado en la búsqueda
     * @return los cursos activos que coinciden con el nombre
     * @throws DAOException si no es posible consultar la base de datos
     */
    public List<Curso> buscarCursosActivos(String nombre)
            throws DAOException {
        String nombreNormalizado = ValidadorCampos.normalizarTexto(nombre);
        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado,
                LONGITUD_MAXIMA_NOMBRE, "nombre del curso");
        return accesoDatosCurso.buscarCursosActivosPorNombre(
                nombreNormalizado);
    }

    /**
     * Busca los cursos concluidos por nombre para asignar calificaciones.
     *
     * @param nombre texto capturado en la búsqueda
     * @return los cursos con inscripciones cuyo periodo ya terminó
     * @throws DAOException si no es posible consultar la base de datos
     */
    public List<Curso> buscarCursosConcluidos(String nombre)
            throws DAOException {
        String nombreNormalizado = ValidadorCampos.normalizarTexto(nombre);
        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado,
                LONGITUD_MAXIMA_NOMBRE, "nombre del curso");
        return accesoDatosCurso.buscarCursosConcluidosPorNombre(
                nombreNormalizado);
    }

    /**
     * Da de baja el curso; conserva sus inscripciones y constancias.
     *
     * @param curso curso seleccionado
     * @return false si el curso ya no estaba activo
     * @throws DAOException si no es posible actualizar la base de datos
     */
    public boolean darDeBajaCurso(Curso curso) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(curso, "curso");
        return accesoDatosCurso.darDeBaja(curso.getNrc());
    }
}
