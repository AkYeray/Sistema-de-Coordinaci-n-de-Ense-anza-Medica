package servicio;

import excepciones.DAOException;
import interfaz.IEstudianteDAO;
import java.util.List;
import modelo.pojo.Estudiante;
import utilidades.Utilidades;
import utilidades.ValidadorCampos;

public class ServicioEstudiante {
    private static final int LONGITUD_MAXIMA_MATRICULA = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 100;
    private static final int VALOR_MINIMO_IDENTIFICADOR = 1;
    private static final String PATRON_MATRICULA = "S\\d{8}";
    private static final String PATRON_NOMBRE = "[\\p{L} ]+";

    /** Mensaje del FA-01 del CU-04. */
    public static final String MENSAJE_DATOS_INVALIDOS =
            "Los datos ingresados son inválidos";
    /** Mensaje del FA-02 del CU-05. */
    public static final String MENSAJE_CAMPOS_NO_VALIDOS =
            "Campos no válidos";

    private final IEstudianteDAO accesoDatosEstudiante;

    public ServicioEstudiante(IEstudianteDAO accesoDatosEstudiante) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosEstudiante, "accesoDatosEstudiante");
        this.accesoDatosEstudiante = accesoDatosEstudiante;
    }

    public String registrarEstudiante(Estudiante estudiante) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(estudiante, "estudiante");

        String matriculaNormalizada = ValidadorCampos.normalizarTexto(estudiante.getMatricula());
        String nombreNormalizado = ValidadorCampos.normalizarTexto(estudiante.getNombre());
        String apellidosNormalizados = ValidadorCampos.normalizarTexto(estudiante.getApellidos());

        ValidadorCampos.exigirTextoRequeridoConLimite(matriculaNormalizada, LONGITUD_MAXIMA_MATRICULA, "matrícula");
        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado, LONGITUD_MAXIMA_NOMBRE, "nombre");
        ValidadorCampos.exigirTextoRequeridoConLimite(apellidosNormalizados, LONGITUD_MAXIMA_APELLIDOS, "apellidos");

        estudiante.setMatricula(matriculaNormalizada);
        estudiante.setNombre(nombreNormalizado);
        estudiante.setApellidos(apellidosNormalizados);

        estudiante.setMatricula(matriculaNormalizada.toUpperCase());
        validarFormato(estudiante);

        if (accesoDatosEstudiante.buscarPorMatricula(estudiante.getMatricula())) {
            return null;
        }

        String contrasenaTemporal = Utilidades.generarContrasenaTemporal();
        if (!accesoDatosEstudiante.registrar(estudiante,
                Utilidades.generarCifradoSHA256(contrasenaTemporal))) {
            return null;
        }
        return contrasenaTemporal;
    }

    private void validarFormato(Estudiante estudiante) {
        if (!estudiante.getMatricula().matches(PATRON_MATRICULA)) {
            throw new IllegalArgumentException(
                    "La matrícula debe ser una S seguida de 8 dígitos.");
        }
        validarFormatoNombre(estudiante);
    }

    private void validarFormatoNombre(Estudiante estudiante) {
        if (!estudiante.getNombre().matches(PATRON_NOMBRE)
                || !estudiante.getApellidos().matches(PATRON_NOMBRE)) {
            throw new IllegalArgumentException(
                    "El nombre y los apellidos solo pueden contener letras.");
        }
    }
    
    public Estudiante consultarEstudiantePorMatricula(String matricula) throws DAOException {
        String matriculaNormalizada = ValidadorCampos.normalizarTexto(matricula);
        ValidadorCampos.exigirTextoRequeridoConLimite(matriculaNormalizada, LONGITUD_MAXIMA_MATRICULA, "matrícula");

        return accesoDatosEstudiante.obtenerEstudiantePorMatricula(matriculaNormalizada);
    }
    
    public boolean actualizarEstudiante(Estudiante estudiante) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(estudiante, "estudiante");

        String matriculaNormalizada = ValidadorCampos.normalizarTexto(estudiante.getMatricula());
        String nombreNormalizado = ValidadorCampos.normalizarTexto(estudiante.getNombre());
        String apellidosNormalizados = ValidadorCampos.normalizarTexto(estudiante.getApellidos());

        ValidadorCampos.exigirTextoRequeridoConLimite(matriculaNormalizada, LONGITUD_MAXIMA_MATRICULA, "matrícula");
        ValidadorCampos.exigirTextoRequeridoConLimite(nombreNormalizado, LONGITUD_MAXIMA_NOMBRE, "nombre");
        ValidadorCampos.exigirTextoRequeridoConLimite(apellidosNormalizados, LONGITUD_MAXIMA_APELLIDOS, "apellidos");

        estudiante.setMatricula(matriculaNormalizada);
        estudiante.setNombre(nombreNormalizado);
        estudiante.setApellidos(apellidosNormalizados);

        validarFormatoNombre(estudiante);

        return accesoDatosEstudiante.actualizar(estudiante);
    }

    public List<Estudiante> buscarEstudiantes(String criterio) throws DAOException {
        if (ValidadorCampos.estaVacio(criterio)) {
            throw new IllegalArgumentException(
                    "Escribe la matrícula o el nombre del estudiante a buscar.");
        }
        return accesoDatosEstudiante.buscarPorMatriculaONombre(
                ValidadorCampos.normalizarTexto(criterio));
    }

    public List<Estudiante> obtenerTodosLosEstudiantes() throws DAOException {
        return accesoDatosEstudiante.obtenerTodosLosEstudiantes();
    }
    
    public boolean asignarAreaAEstudiante(String matriculaEstudiante, int idArea) throws DAOException {
    String matriculaNormalizada = ValidadorCampos.normalizarTexto(matriculaEstudiante);
    ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada, "matrícula");

    if (idArea < VALOR_MINIMO_IDENTIFICADOR) {
        throw new IllegalArgumentException("El identificador del área debe ser un número entero positivo.");
    }

    return accesoDatosEstudiante.asignarArea(matriculaNormalizada, idArea);
}

    public boolean asignarTutorAEstudiante(String matriculaEstudiante, int idTutor) throws DAOException {
        String matriculaNormalizada = ValidadorCampos.normalizarTexto(matriculaEstudiante);
        ValidadorCampos.exigirTextoObligatorio(matriculaNormalizada, "matrícula");

        if (idTutor < VALOR_MINIMO_IDENTIFICADOR) {
            throw new IllegalArgumentException("El identificador del tutor debe ser un número entero positivo.");
        }

        return accesoDatosEstudiante.asignarTutor(matriculaNormalizada, idTutor);
    }
}
