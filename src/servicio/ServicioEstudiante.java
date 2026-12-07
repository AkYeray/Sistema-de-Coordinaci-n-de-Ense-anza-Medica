/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import excepciones.DAOException;
import interfaz.IEstudianteDAO;
import java.util.List;
import modelo.pojo.Estudiante;
import utilidades.ValidadorCampos;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: clase intermedia de la clase EstudianteDAO y su determinados 
 *  Controllers
 */
public class ServicioEstudiante {
    private static final int LONGITUD_MAXIMA_MATRICULA = 20;
    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 100;
    private static final int VALOR_MINIMO_IDENTIFICADOR = 1;
    // Matrícula institucional: S seguida de 8 dígitos (ej. S20012345)
    private static final String PATRON_MATRICULA = "S\\d{8}";
    // Letras (incluye acentos y ñ) y espacios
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

    public boolean registrarEstudiante(Estudiante estudiante) throws DAOException {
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

        // La matrícula se guarda en mayúsculas para no duplicarla por formato
        estudiante.setMatricula(matriculaNormalizada.toUpperCase());
        validarFormato(estudiante);

        // FA-02: una matrícula ya registrada se informa con false
        if (accesoDatosEstudiante.buscarPorMatricula(estudiante.getMatricula())) {
            return false;
        }

        return accesoDatosEstudiante.registrar(estudiante);
    }

    // FA-01: además de obligatorios, los datos deben tener un formato válido
    private void validarFormato(Estudiante estudiante) {
        if (!estudiante.getMatricula().matches(PATRON_MATRICULA)) {
            throw new IllegalArgumentException(
                    "La matrícula debe ser una S seguida de 8 dígitos.");
        }
        validarFormatoNombre(estudiante);
    }

    // Nombre y apellidos solo admiten letras (CU-04 y CU-05)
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

        // FA-02 del CU-05: la matrícula no se modifica, solo se revisan
        // nombre y apellidos
        validarFormatoNombre(estudiante);

        return accesoDatosEstudiante.actualizar(estudiante);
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
