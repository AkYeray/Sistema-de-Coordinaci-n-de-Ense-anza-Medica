/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.IEstudianteDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.pojo.Estudiante;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: clase que integra las consultas a la base de datos de
 *  Estudiante
 *  
 */
public class EstudianteDAO implements IEstudianteDAO{
    
    private static final String CONSULTA_EXISTE_POR_MATRICULA =
            "SELECT 1 FROM Estudiante WHERE matricula = ?";

    private static final String CONSULTA_INSERTAR_ESTUDIANTE =
            "INSERT INTO Estudiante (matricula, nombre, apellidos) VALUES "
            + "(?, ?, ?)";
    
    private static final String CONSULTA_BUSCAR_POR_MATRICULA =
            "SELECT matricula, nombre, apellidos, id_tutor, idArea FROM Estudiante WHERE"
            + " matricula = ?";
    
    private static final String CONSULTA_ACTUALIZAR_ESTUDIANTE =
            "UPDATE Estudiante SET nombre = ?, apellidos = ? WHERE matricula = ?";
    
    private static final String CONSULTA_OBTENER_TODOS_ESTUDIANTES =
            "SELECT matricula, nombre, apellidos, id_tutor, idArea FROM Estudiante "
            + "ORDER BY apellidos, nombre";
    
    private static final String CONSULTA_ASIGNAR_AREA_ESTUDIANTE =
        "UPDATE Estudiante SET idArea = ? WHERE matricula = ?";

    // PrC-03 del CU-07: solo se asigna si el estudiante aún no tiene tutor
    private static final String CONSULTA_ASIGNAR_TUTOR_ESTUDIANTE =
        "UPDATE Estudiante SET id_tutor = ? WHERE matricula = ? "
        + "AND id_tutor IS NULL";
    
    private final Connection conexion;

    public EstudianteDAO(Connection conexion) {
        this.conexion = conexion;
    }
    
    @Override
    public boolean buscarPorMatricula(String matricula) throws DAOException{
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new DAOException("La matrícula no puede estar vacía.");
        }

        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_EXISTE_POR_MATRICULA)) {
            sentenciaPreparada.setString(1, matricula.trim());
            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al verificar si existe el estudiante con matrícula: " + matricula, excepcion);
        }
    }
    
    @Override
    public boolean registrar(Estudiante estudiante)throws DAOException{
        if (estudiante == null) {
            throw new DAOException("El objeto estudiante no puede ser nulo.");
        }

        String matriculaLimpia = estudiante.getMatricula() != null ? estudiante.getMatricula().trim() : "";

        // FA-02: una matrícula repetida no es error de conexión, se informa
        // con false
        if (buscarPorMatricula(matriculaLimpia)) {
            return false;
        }

        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_INSERTAR_ESTUDIANTE)) {
            sentenciaPreparada.setString(1, matriculaLimpia);
            sentenciaPreparada.setString(2, estudiante.getNombre());
            sentenciaPreparada.setString(3, estudiante.getApellidos());

            int filasInsertadas = sentenciaPreparada.executeUpdate();
            return filasInsertadas > 0;

        } catch (SQLException excepcion) {
            // Otro usuario pudo registrar la misma matrícula al mismo tiempo
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                return false;
            }
            throw new DAOException("Error al registrar el estudiante en la base de datos.", excepcion);
        }
    }
    @Override
    public Estudiante obtenerEstudiantePorMatricula(String matricula) throws DAOException {
        String matriculaLimpia = matricula != null ? matricula.trim() : "";
        if (matriculaLimpia.isEmpty()) {
            throw new DAOException("La matrícula no puede estar vacía para consultar.");
        }

        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_BUSCAR_POR_MATRICULA)) {
            sentenciaPreparada.setString(1, matriculaLimpia);

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                if (resultado.next()) {
                    Estudiante estudianteEncontrado = new Estudiante();
                    estudianteEncontrado.setMatricula(resultado.getString("matricula"));
                    estudianteEncontrado.setNombre(resultado.getString("nombre"));
                    estudianteEncontrado.setApellidos(resultado.getString("apellidos"));

                    int identificadorTutor = resultado.getInt("id_tutor");
                    if (!resultado.wasNull()) {
                        estudianteEncontrado.setIdTutor(identificadorTutor);
                    }
                    
                    int identificadorArea = resultado.getInt("idArea");
                    if (!resultado.wasNull()) {
                        estudianteEncontrado.setIdArea(identificadorArea);
                    }

                    return estudianteEncontrado;
                }
                return null;
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al consultar el estudiante con matrícula: " + matriculaLimpia, excepcion);
        }
    }
    
    public boolean actualizar(Estudiante estudiante) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_ACTUALIZAR_ESTUDIANTE)) {
            sentenciaPreparada.setString(1, estudiante.getNombre());
            sentenciaPreparada.setString(2, estudiante.getApellidos());
            sentenciaPreparada.setString(3, estudiante.getMatricula());

            int filasActualizadas = sentenciaPreparada.executeUpdate();
            return filasActualizadas > 0;

        } catch (SQLException excepcion) {
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "No se pudo actualizar el estudiante: verifique que el identificador del tutor exista o los datos sean válidos.",
                        excepcion
                );
            }
            throw new DAOException("Error al actualizar el estudiante en la base de datos.", excepcion);
        }
    }
    
    @Override
    public List<Estudiante> obtenerTodosLosEstudiantes() throws DAOException {
        List<Estudiante> listaEstudiantes = new ArrayList<>();

        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_OBTENER_TODOS_ESTUDIANTES);
             ResultSet conjuntoResultados = sentenciaPreparada.executeQuery()) {

            while (conjuntoResultados.next()) {
                Estudiante estudiante = new Estudiante();
                estudiante.setMatricula(conjuntoResultados.getString("matricula"));
                estudiante.setNombre(conjuntoResultados.getString("nombre"));
                estudiante.setApellidos(conjuntoResultados.getString("apellidos"));

                int identificadorTutor = conjuntoResultados.getInt("id_tutor");
                if (!conjuntoResultados.wasNull()) {
                    estudiante.setIdTutor(identificadorTutor);
                } else {
                    estudiante.setIdTutor(null);
                }
                int identificadorArea = conjuntoResultados.getInt("idArea");
                if (!conjuntoResultados.wasNull()) {
                    estudiante.setIdArea(identificadorArea);
                } else {
                    estudiante.setIdArea(null);
                }

                listaEstudiantes.add(estudiante);
            }

            return listaEstudiantes;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al consultar el listado de estudiantes.", excepcion);
        }
    }
    
    @Override
    public boolean asignarArea(String matriculaEstudiante, int identificadorArea) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_ASIGNAR_AREA_ESTUDIANTE)) {
            sentenciaPreparada.setInt(1, identificadorArea);
            sentenciaPreparada.setString(2, matriculaEstudiante);

            int filasActualizadas = sentenciaPreparada.executeUpdate();
            return filasActualizadas > 0;

        } catch (SQLException excepcion) {
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "No se pudo asignar el área: verifique que el área exista en el catálogo.",
                        excepcion
                );
            }
            throw new DAOException("Error al asignar el área al estudiante en la base de datos.", excepcion);
        }
    }

    @Override
    public boolean asignarTutor(String matriculaEstudiante, int identificadorTutor) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_ASIGNAR_TUTOR_ESTUDIANTE)) {
            sentenciaPreparada.setInt(1, identificadorTutor);
            sentenciaPreparada.setString(2, matriculaEstudiante);

            // false si el estudiante ya tenía tutor
            int filasActualizadas = sentenciaPreparada.executeUpdate();
            return filasActualizadas > 0;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al asignar el tutor al estudiante en la base de datos.", excepcion);
        }
    }
}
