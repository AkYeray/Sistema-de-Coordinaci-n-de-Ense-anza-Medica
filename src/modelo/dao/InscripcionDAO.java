package modelo.dao;

import excepciones.DAOException;
import interfaz.IInscripcionDAO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import modelo.pojo.Curso;
import modelo.pojo.Estudiante;
import modelo.pojo.Horario;
import modelo.pojo.Inscripcion;

public class InscripcionDAO implements IInscripcionDAO{

private static final String CONSULTA_INSERTAR_INSCRIPCION =
            "INSERT INTO Inscripcion (matricula, nrc, fechaInicio, fechaFin) VALUES (?, ?, ?, ?)";

    private static final String CONSULTA_INSCRIPCIONES_CONCLUIDAS_CURSO =
            "SELECT i.matricula, i.nrc, i.fechaInicio, i.fechaFin, "
            + "i.calificacion, i.anioResidencia, e.nombre, e.apellidos "
            + "FROM Inscripcion i "
            + "INNER JOIN Estudiante e ON e.matricula = i.matricula "
            + "WHERE i.nrc = ? AND i.fechaFin < CURDATE() "
            + "ORDER BY e.apellidos, e.nombre";

    private static final String CONSULTA_ESTA_INSCRITO =
            "SELECT 1 FROM Inscripcion WHERE matricula = ? AND nrc = ?";

    private static final String CONSULTA_TIENE_CALIFICACION =
            "SELECT calificacion IS NOT NULL AS calificada "
            + "FROM Inscripcion WHERE matricula = ? AND nrc = ?";

    private static final String CONSULTA_REGISTRAR_CALIFICACION =
            "UPDATE Inscripcion SET calificacion = ?, anioResidencia = ? "
            + "WHERE matricula = ? AND nrc = ? AND calificacion IS NULL";

    private static final String CONSULTA_INSCRIPCIONES_ESTUDIANTE =
            "SELECT i.matricula, i.nrc, i.fechaInicio, i.fechaFin, "
            + "i.calificacion, i.anioResidencia, i.revisionSolicitada, "
            + "c.nombre, c.descripcion, c.estatus, "
            + "h.idHorario, h.dia, h.Entrada, h.Salida, "
            + "co.estadoValidacion "
            + "FROM Inscripcion i "
            + "INNER JOIN Curso c ON c.nrc = i.nrc "
            + "LEFT JOIN Horario h ON h.idHorario = c.idHorario "
            + "LEFT JOIN Constancia co "
            + "ON co.matricula = i.matricula AND co.nrc = i.nrc "
            + "WHERE i.matricula = ? "
            + "ORDER BY i.fechaInicio DESC, c.nombre";

    private static final String CONSULTA_SOLICITAR_REVISION =
            "UPDATE Inscripcion SET revisionSolicitada = TRUE "
            + "WHERE matricula = ? AND nrc = ? "
            + "AND calificacion IS NOT NULL AND revisionSolicitada = FALSE";

    private final Connection conexion;

    public InscripcionDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean registrar(Inscripcion inscripcion) throws DAOException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_INSERTAR_INSCRIPCION)) {
            sentenciaPreparada.setString(1, inscripcion.getMatriculaEstudiante());
            sentenciaPreparada.setInt(2, inscripcion.getNrcCurso());
            sentenciaPreparada.setDate(3, Date.valueOf(inscripcion.getFechaInicio()));
            sentenciaPreparada.setDate(4, Date.valueOf(inscripcion.getFechaFin()));

            int filasInsertadas = sentenciaPreparada.executeUpdate();
            return filasInsertadas > 0;

        } catch (SQLException excepcion) {
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                throw new DAOException(
                        "No se pudo asignar el curso: verifique que el estudiante y el curso existan y que no estén ya inscritos.",
                        excepcion
                );
            }
            throw new DAOException("Error al registrar la inscripción en la base de datos.", excepcion);
        }
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesConcluidasPorCurso(
            Integer nrc) throws DAOException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                CONSULTA_INSCRIPCIONES_CONCLUIDAS_CURSO)) {
            sentencia.setInt(1, nrc);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    inscripciones.add(convertirInscripcion(resultado));
                }
            }
            return inscripciones;
        } catch (SQLException excepcion) {
            throw new DAOException(
                    "Error al consultar los estudiantes inscritos.",
                    excepcion);
        }
    }

    @Override
    public boolean estaInscrito(String matricula, Integer nrc)
            throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_ESTA_INSCRITO)) {
            sentencia.setString(1, matricula);
            sentencia.setInt(2, nrc);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcion) {
            throw new DAOException(
                    "Error al verificar la inscripción del estudiante.",
                    excepcion);
        }
    }

    @Override
    public boolean tieneCalificacion(String matricula, Integer nrc)
            throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_TIENE_CALIFICACION)) {
            sentencia.setString(1, matricula);
            sentencia.setInt(2, nrc);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() && resultado.getBoolean("calificada");
            }
        } catch (SQLException excepcion) {
            throw new DAOException(
                    "Error al verificar la calificación del estudiante.",
                    excepcion);
        }
    }

    @Override
    public boolean registrarCalificacion(Inscripcion inscripcion)
            throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_REGISTRAR_CALIFICACION)) {
            sentencia.setBigDecimal(1, new BigDecimal(
                    inscripcion.getCalificacion().toString()));
            sentencia.setInt(2, inscripcion.getAnioResidencia());
            sentencia.setString(3, inscripcion.getMatriculaEstudiante());
            sentencia.setInt(4, inscripcion.getNrcCurso());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al registrar la calificación.",
                    excepcion);
        }
    }

    @Override
    public List<Inscripcion> obtenerInscripcionesPorEstudiante(
            String matricula) throws DAOException {
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(
                CONSULTA_INSCRIPCIONES_ESTUDIANTE)) {
            sentencia.setString(1, matricula);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    inscripciones.add(
                            convertirInscripcionConCurso(resultado));
                }
            }
            return inscripciones;
        } catch (SQLException excepcion) {
            throw new DAOException(
                    "Error al consultar los cursos del estudiante.",
                    excepcion);
        }
    }

    @Override
    public boolean solicitarRevision(String matricula, Integer nrc)
            throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_SOLICITAR_REVISION)) {
            sentencia.setString(1, matricula);
            sentencia.setInt(2, nrc);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            throw new DAOException(
                    "Error al solicitar la revisión de la calificación.",
                    excepcion);
        }
    }

    private Inscripcion convertirInscripcionConCurso(ResultSet resultado)
            throws SQLException {
        Curso curso = new Curso();
        curso.setNrc(resultado.getInt("nrc"));
        curso.setNombre(resultado.getString("nombre"));
        curso.setDescripcion(resultado.getString("descripcion"));
        curso.setEstatus(resultado.getBoolean("estatus"));
        if (resultado.getObject("idHorario") != null) {
            Horario horario = new Horario();
            horario.setIdHorario(resultado.getInt("idHorario"));
            horario.setDia(resultado.getInt("dia"));
            horario.setEntrada(resultado.getObject("Entrada",
                    LocalDateTime.class));
            horario.setSalida(resultado.getObject("Salida",
                    LocalDateTime.class));
            curso.setHorario(horario);
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setMatriculaEstudiante(resultado.getString("matricula"));
        inscripcion.setNrcCurso(curso.getNrc());
        inscripcion.setFechaInicio(resultado.getObject("fechaInicio",
                LocalDate.class));
        inscripcion.setFechaFin(resultado.getObject("fechaFin",
                LocalDate.class));
        BigDecimal calificacion = resultado.getBigDecimal("calificacion");
        inscripcion.setCalificacion(calificacion == null
                ? null : calificacion.floatValue());
        inscripcion.setAnioResidencia(
                (Integer) resultado.getObject("anioResidencia"));
        inscripcion.setRevisionSolicitada(
                resultado.getBoolean("revisionSolicitada"));
        Object estadoValidacion = resultado.getObject("estadoValidacion");
        inscripcion.setConstanciaValidada(estadoValidacion == null
                ? null : resultado.getBoolean("estadoValidacion"));
        inscripcion.setCurso(curso);
        return inscripcion;
    }

    private Inscripcion convertirInscripcion(ResultSet resultado)
            throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setMatricula(resultado.getString("matricula"));
        estudiante.setNombre(resultado.getString("nombre"));
        estudiante.setApellidos(resultado.getString("apellidos"));

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setMatriculaEstudiante(estudiante.getMatricula());
        inscripcion.setNrcCurso(resultado.getInt("nrc"));
        inscripcion.setFechaInicio(resultado.getObject("fechaInicio",
                LocalDate.class));
        inscripcion.setFechaFin(resultado.getObject("fechaFin",
                LocalDate.class));
        BigDecimal calificacion = resultado.getBigDecimal("calificacion");
        inscripcion.setCalificacion(calificacion == null
                ? null : calificacion.floatValue());
        inscripcion.setAnioResidencia(
                (Integer) resultado.getObject("anioResidencia"));
        inscripcion.setEstudiante(estudiante);
        return inscripcion;
    }
    
}
