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

public class EstudianteDAO implements IEstudianteDAO{
    
    private static final String CONSULTA_EXISTE_POR_MATRICULA =
            "SELECT 1 FROM Estudiante WHERE matricula = ?";

    private static final String CONSULTA_INSERTAR_ESTUDIANTE =
            "INSERT INTO Estudiante (matricula, nombre, apellidos) VALUES "
            + "(?, ?, ?)";

    private static final String CONSULTA_INSERTAR_USUARIO =
            "INSERT INTO Usuario (nombreUsuario, contrasena, tipoUsuario, "
            + "matricula, activo) VALUES (?, ?, 'ESTUDIANTE', ?, TRUE)";
    
    private static final String CONSULTA_BUSCAR_POR_MATRICULA =
            "SELECT matricula, nombre, apellidos, id_tutor, idArea FROM Estudiante WHERE"
            + " matricula = ?";
    
    private static final String CONSULTA_ACTUALIZAR_ESTUDIANTE =
            "UPDATE Estudiante SET nombre = ?, apellidos = ? WHERE matricula = ?";
    
    private static final String CONSULTA_OBTENER_TODOS_ESTUDIANTES =
            "SELECT matricula, nombre, apellidos, id_tutor, idArea FROM Estudiante "
            + "ORDER BY apellidos, nombre";
    
    private static final String CONSULTA_BUSCAR_ESTUDIANTES =
            "SELECT e.matricula, e.nombre, e.apellidos, e.id_tutor, e.idArea, "
            + "CONCAT(p.nombre, ' ', p.apellidos) AS nombreTutor, "
            + "a.nombre AS nombreArea "
            + "FROM Estudiante e "
            + "LEFT JOIN Personal p ON p.id_tutor = e.id_tutor "
            + "LEFT JOIN Area a ON a.idArea = e.idArea "
            + "WHERE e.matricula LIKE ? "
            + "OR CONCAT(e.nombre, ' ', e.apellidos) LIKE ? "
            + "ORDER BY e.apellidos, e.nombre";

    private static final String CONSULTA_ASIGNAR_AREA_ESTUDIANTE =
        "UPDATE Estudiante SET idArea = ? WHERE matricula = ?";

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
    public boolean registrar(Estudiante estudiante, String contrasenaCifrada)
            throws DAOException {
        if (estudiante == null) {
            throw new DAOException("El objeto estudiante no puede ser nulo.");
        }

        String matriculaLimpia = estudiante.getMatricula() != null ? estudiante.getMatricula().trim() : "";

        if (buscarPorMatricula(matriculaLimpia)) {
            return false;
        }

        try {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_INSERTAR_ESTUDIANTE)) {
                sentenciaPreparada.setString(1, matriculaLimpia);
                sentenciaPreparada.setString(2, estudiante.getNombre());
                sentenciaPreparada.setString(3, estudiante.getApellidos());
                sentenciaPreparada.executeUpdate();
            }
            insertarUsuario(matriculaLimpia, contrasenaCifrada);
            conexion.commit();
            return true;
        } catch (SQLException excepcion) {
            deshacerCambios();
            if (excepcion.getSQLState() != null && excepcion.getSQLState().startsWith("23")) {
                return false;
            }
            throw new DAOException("Error al registrar el estudiante en la base de datos.", excepcion);
        } finally {
            restablecerConfirmacionAutomatica();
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
    public List<Estudiante> buscarPorMatriculaONombre(String criterio) throws DAOException {
        List<Estudiante> estudiantesEncontrados = new ArrayList<>();
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(CONSULTA_BUSCAR_ESTUDIANTES)) {
            sentenciaPreparada.setString(1, "%" + criterio + "%");
            sentenciaPreparada.setString(2, "%" + criterio + "%");
            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                while (resultado.next()) {
                    estudiantesEncontrados.add(convertirEstudianteConNombres(resultado));
                }
            }
            return estudiantesEncontrados;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al buscar estudiantes.", excepcion);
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

            int filasActualizadas = sentenciaPreparada.executeUpdate();
            return filasActualizadas > 0;

        } catch (SQLException excepcion) {
            throw new DAOException("Error al asignar el tutor al estudiante en la base de datos.", excepcion);
        }
    }

    private Estudiante convertirEstudianteConNombres(ResultSet resultado) throws SQLException {
        Estudiante estudiante = new Estudiante();
        estudiante.setMatricula(resultado.getString("matricula"));
        estudiante.setNombre(resultado.getString("nombre"));
        estudiante.setApellidos(resultado.getString("apellidos"));
        int identificadorTutor = resultado.getInt("id_tutor");
        estudiante.setIdTutor(resultado.wasNull() ? null : identificadorTutor);
        int identificadorArea = resultado.getInt("idArea");
        estudiante.setIdArea(resultado.wasNull() ? null : identificadorArea);
        estudiante.setNombreTutor(resultado.getString("nombreTutor"));
        estudiante.setNombreArea(resultado.getString("nombreArea"));
        return estudiante;
    }

    private void insertarUsuario(String matricula, String contrasenaCifrada)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_INSERTAR_USUARIO)) {
            sentencia.setString(1, matricula);
            sentencia.setString(2, contrasenaCifrada);
            sentencia.setString(3, matricula);
            sentencia.executeUpdate();
        }
    }

    private void deshacerCambios() {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
        }
    }

    private void restablecerConfirmacionAutomatica() {
        try {
            conexion.setAutoCommit(true);
        } catch (SQLException excepcion) {
        }
    }
}
