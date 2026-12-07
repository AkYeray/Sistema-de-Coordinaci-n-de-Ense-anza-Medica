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

        if (accesoDatosEstudiante.buscarPorMatricula(matriculaNormalizada)) {
            throw new DAOException("Ya existe un estudiante registrado con la matrícula: " + matriculaNormalizada);
        }

        return accesoDatosEstudiante.registrar(estudiante);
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
}
