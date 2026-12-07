/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.dao;

import excepciones.DAOException;
import interfaz.ICursoDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import modelo.pojo.Curso;
import modelo.pojo.Horario;

/**
/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: clase que integra las consultas a la base de datos de
 *  Curso
 */
public class CursoDAO implements ICursoDAO{

    private static final String CONSULTA_INSERTAR_CURSO =
            "INSERT INTO Curso (nrc, nombre, descripcion, idHorario) "
            + "VALUES (?, ?, ?, ?)";

    private static final String CONSULTA_INSERTAR_HORARIO =
            "INSERT INTO Horario (dia, Entrada, Salida) VALUES (?, ?, ?)";
    
    // Un curso dado de baja ya no está disponible para nuevas asignaciones
    private static final String CONSULTA_OBTENER_TODOS_CURSOS =
            "SELECT nrc, nombre, descripcion FROM Curso "
            + "WHERE estatus = TRUE ORDER BY nombre";

    private static final String CONSULTA_BUSCAR_CURSOS_ACTIVOS =
            "SELECT c.nrc, c.nombre, c.descripcion, c.estatus, "
            + "h.idHorario, h.dia, h.Entrada, h.Salida "
            + "FROM Curso c "
            + "INNER JOIN Horario h ON h.idHorario = c.idHorario "
            + "WHERE c.estatus = TRUE AND c.nombre LIKE ? "
            + "ORDER BY c.nombre";

    // Concluido: alguna inscripción del curso terminó antes de hoy
    private static final String CONSULTA_BUSCAR_CURSOS_CONCLUIDOS =
            "SELECT c.nrc, c.nombre, c.descripcion, c.estatus, "
            + "h.idHorario, h.dia, h.Entrada, h.Salida "
            + "FROM Curso c "
            + "INNER JOIN Horario h ON h.idHorario = c.idHorario "
            + "WHERE c.estatus = TRUE AND c.nombre LIKE ? "
            + "AND EXISTS (SELECT 1 FROM Inscripcion i "
            + "WHERE i.nrc = c.nrc AND i.fechaFin < CURDATE()) "
            + "ORDER BY c.nombre";

    private static final String CONSULTA_DAR_DE_BAJA_CURSO =
            "UPDATE Curso SET estatus = FALSE "
            + "WHERE nrc = ? AND estatus = TRUE";

    private final Connection conexion;

    public CursoDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean registrar(Curso curso) throws DAOException {
        try {
            // El horario y el curso se guardan juntos para no dejar un
            // horario sin curso cuando el registro del curso falla
            conexion.setAutoCommit(false);
            int identificadorHorario = insertarHorario(curso.getHorario());
            boolean registrado = insertarCurso(curso, identificadorHorario);
            conexion.commit();
            curso.setIdHorario(identificadorHorario);
            return registrado;

        } catch (SQLException excepcion) {
            deshacerCambios();
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "Ya existe un curso registrado con ese NRC o se violó una restricción de integridad.",
                        excepcion
                );
            }
            throw new DAOException("Error al registrar el curso en la base de datos.", excepcion);
        } finally {
            restablecerConfirmacionAutomatica();
        }
    }

    private int insertarHorario(Horario horario) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                CONSULTA_INSERTAR_HORARIO, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, horario.getDia());
            // LocalDateTime se guarda tal cual; Timestamp lo convertiría a
            // la zona horaria del servidor (UTC) y adelantaría la hora
            sentencia.setObject(2, horario.getEntrada());
            sentencia.setObject(3, horario.getSalida());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (!llaves.next()) {
                    throw new SQLException(
                            "No se obtuvo el identificador del horario.");
                }
                return llaves.getInt(1);
            }
        }
    }

    private boolean insertarCurso(Curso curso, int identificadorHorario)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_INSERTAR_CURSO)) {
            sentencia.setInt(1, curso.getNrc());
            sentencia.setString(2, curso.getNombre());
            if (curso.getDescripcion() != null
                    && !curso.getDescripcion().isEmpty()) {
                sentencia.setString(3, curso.getDescripcion());
            } else {
                sentencia.setNull(3, Types.VARCHAR);
            }
            sentencia.setInt(4, identificadorHorario);
            return sentencia.executeUpdate() > 0;
        }
    }

    private void deshacerCambios() {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            // El error original es el que se informa al usuario
        }
    }

    private void restablecerConfirmacionAutomatica() {
        try {
            conexion.setAutoCommit(true);
        } catch (SQLException excepcion) {
            // La conexión se cierra al cerrar la ventana
        }
    }


    @Override
    public void eliminar(Integer nrc) throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Curso buscarPorNrc(Integer nrc) throws DAOException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public List<Curso> obtenerTodosLosCursos() throws DAOException {
        List<Curso> listaCursos = new ArrayList<>();

        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_OBTENER_TODOS_CURSOS);
             ResultSet conjuntoResultados = sentenciaPreparada.executeQuery()) {

            while (conjuntoResultados.next()) {
                Curso curso = new Curso();
                curso.setNrc(conjuntoResultados.getInt("nrc"));
                curso.setNombre(conjuntoResultados.getString("nombre"));
                curso.setDescripcion(conjuntoResultados.getString("descripcion"));

                listaCursos.add(curso);
            }

            return listaCursos;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al consultar el listado de cursos.", excepcion);
    
        }
    }

    @Override
    public List<Curso> buscarCursosActivosPorNombre(String nombre)
            throws DAOException {
        List<Curso> cursosEncontrados = new ArrayList<>();
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_BUSCAR_CURSOS_ACTIVOS)) {
            sentencia.setString(1, "%" + nombre + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    cursosEncontrados.add(convertirCursoConHorario(resultado));
                }
            }
            return cursosEncontrados;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al buscar los cursos activos.",
                    excepcion);
        }
    }

    @Override
    public List<Curso> buscarCursosConcluidosPorNombre(String nombre)
            throws DAOException {
        List<Curso> cursosEncontrados = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                CONSULTA_BUSCAR_CURSOS_CONCLUIDOS)) {
            sentencia.setString(1, "%" + nombre + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    cursosEncontrados.add(convertirCursoConHorario(resultado));
                }
            }
            return cursosEncontrados;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al buscar los cursos concluidos.",
                    excepcion);
        }
    }

    @Override
    public boolean darDeBaja(Integer nrc) throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_DAR_DE_BAJA_CURSO)) {
            sentencia.setInt(1, nrc);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al dar de baja el curso.",
                    excepcion);
        }
    }

    private Curso convertirCursoConHorario(ResultSet resultado)
            throws SQLException {
        Horario horario = new Horario();
        horario.setIdHorario(resultado.getInt("idHorario"));
        horario.setDia(resultado.getInt("dia"));
        // Se lee como LocalDateTime para no aplicar la zona horaria
        horario.setEntrada(resultado.getObject("Entrada",
                LocalDateTime.class));
        horario.setSalida(resultado.getObject("Salida",
                LocalDateTime.class));

        Curso curso = new Curso();
        curso.setNrc(resultado.getInt("nrc"));
        curso.setNombre(resultado.getString("nombre"));
        curso.setDescripcion(resultado.getString("descripcion"));
        curso.setEstatus(resultado.getBoolean("estatus"));
        curso.setIdHorario(horario.getIdHorario());
        curso.setHorario(horario);
        return curso;
    }
}
