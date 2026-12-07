package modelo.dao;

import excepciones.DAOException;
import interfaz.IPersonalDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.pojo.Personal;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Acceso a datos del personal y de su cuenta de acceso.
 */
public class PersonalDAO implements IPersonalDAO {

    private static final String CONSULTA_EXISTE_CORREO =
            "SELECT 1 FROM Personal WHERE correo = ? "
            + "UNION SELECT 1 FROM Usuario WHERE nombreUsuario = ?";
    private static final String CONSULTA_INSERTAR_PERSONAL =
            "INSERT INTO Personal (nombre, apellidos, correo, rol, estatus) "
            + "VALUES (?, ?, ?, ?, TRUE)";
    private static final String CONSULTA_INSERTAR_USUARIO =
            "INSERT INTO Usuario (nombreUsuario, contrasena, tipoUsuario, "
            + "id_tutor, activo) VALUES (?, ?, 'PERSONAL', ?, TRUE)";
    private static final String CONSULTA_BUSCAR_PERSONAL =
            "SELECT id_tutor, nombre, apellidos, correo, rol, estatus "
            + "FROM Personal "
            + "WHERE CONCAT(nombre, ' ', apellidos) LIKE ? OR correo LIKE ? "
            + "ORDER BY apellidos, nombre";
    private static final String CONSULTA_EXISTE_OTRO_CORREO =
            "SELECT 1 FROM Personal WHERE correo = ? AND id_tutor <> ? "
            + "UNION SELECT 1 FROM Usuario WHERE nombreUsuario = ? "
            + "AND (id_tutor IS NULL OR id_tutor <> ?)";
    private static final String CONSULTA_ACTUALIZAR_PERSONAL =
            "UPDATE Personal SET nombre = ?, apellidos = ?, correo = ?, "
            + "rol = ? WHERE id_tutor = ?";
    // Solo cambia el usuario si era el correo; otros usuarios se conservan
    private static final String CONSULTA_ACTUALIZAR_USUARIO =
            "UPDATE Usuario SET nombreUsuario = ? "
            + "WHERE id_tutor = ? AND nombreUsuario = ?";
    // Solo el personal activo con rol Tutor puede asignarse a un estudiante
    private static final String CONSULTA_TUTORES_ACTIVOS =
            "SELECT id_tutor, nombre, apellidos, correo, rol, estatus "
            + "FROM Personal WHERE rol = 'Tutor' AND estatus = TRUE "
            + "ORDER BY apellidos, nombre";
    private static final String PREFIJO_VIOLACION_INTEGRIDAD = "23";

    private final Connection conexion;

    /**
     * Crea el acceso a datos con la conexión que se usará en las consultas.
     *
     * @param conexion conexión abierta a la base de datos
     */
    public PersonalDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean existeCorreo(String correo) throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_EXISTE_CORREO)) {
            sentencia.setString(1, correo);
            sentencia.setString(2, correo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al verificar el correo del "
                    + "personal.", excepcion);
        }
    }

    // Personal y Usuario se guardan juntos para no dejar personal sin cuenta
    @Override
    public boolean registrar(Personal personal, String contrasenaCifrada)
            throws DAOException {
        try {
            conexion.setAutoCommit(false);
            int idPersonal = insertarPersonal(personal);
            insertarUsuario(personal.getCorreo(), contrasenaCifrada,
                    idPersonal);
            conexion.commit();
            personal.setIdPersonal(idPersonal);
            return true;
        } catch (SQLException excepcion) {
            deshacerCambios();
            // Otra persona pudo registrar el mismo correo tras la validación
            if (excepcion.getSQLState() != null && excepcion.getSQLState()
                    .startsWith(PREFIJO_VIOLACION_INTEGRIDAD)) {
                return false;
            }
            throw new DAOException("Error al registrar al personal.",
                    excepcion);
        } finally {
            restablecerConfirmacionAutomatica();
        }
    }

    @Override
    public List<Personal> buscarPorNombreOCorreo(String criterio)
            throws DAOException {
        List<Personal> personalEncontrado = new ArrayList<>();
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_BUSCAR_PERSONAL)) {
            sentencia.setString(1, "%" + criterio + "%");
            sentencia.setString(2, "%" + criterio + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    personalEncontrado.add(convertirPersonal(resultado));
                }
            }
            return personalEncontrado;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al buscar al personal.",
                    excepcion);
        }
    }

    @Override
    public List<Personal> obtenerTutoresActivos() throws DAOException {
        List<Personal> tutores = new ArrayList<>();
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_TUTORES_ACTIVOS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                tutores.add(convertirPersonal(resultado));
            }
            return tutores;
        } catch (SQLException excepcion) {
            throw new DAOException("Error al consultar los tutores.",
                    excepcion);
        }
    }

    @Override
    public boolean existeOtroCorreo(String correo, Integer idPersonal)
            throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_EXISTE_OTRO_CORREO)) {
            sentencia.setString(1, correo);
            sentencia.setInt(2, idPersonal);
            sentencia.setString(3, correo);
            sentencia.setInt(4, idPersonal);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al verificar el correo del "
                    + "personal.", excepcion);
        }
    }

    // Personal y Usuario se actualizan juntos para que el acceso no se pierda
    @Override
    public boolean actualizar(Personal personal, String correoAnterior)
            throws DAOException {
        try {
            conexion.setAutoCommit(false);
            actualizarDatosPersonal(personal);
            actualizarNombreUsuario(personal.getCorreo(),
                    personal.getIdPersonal(), correoAnterior);
            conexion.commit();
            return true;
        } catch (SQLException excepcion) {
            deshacerCambios();
            // Otra persona pudo usar el mismo correo tras la validación
            if (excepcion.getSQLState() != null && excepcion.getSQLState()
                    .startsWith(PREFIJO_VIOLACION_INTEGRIDAD)) {
                return false;
            }
            throw new DAOException("Error al actualizar al personal.",
                    excepcion);
        } finally {
            restablecerConfirmacionAutomatica();
        }
    }

    private void actualizarDatosPersonal(Personal personal)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_ACTUALIZAR_PERSONAL)) {
            sentencia.setString(1, personal.getNombre());
            sentencia.setString(2, personal.getApellidos());
            sentencia.setString(3, personal.getCorreo());
            sentencia.setString(4, personal.getRol());
            sentencia.setInt(5, personal.getIdPersonal());
            sentencia.executeUpdate();
        }
    }

    private void actualizarNombreUsuario(String correoNuevo,
            int idPersonal, String correoAnterior) throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_ACTUALIZAR_USUARIO)) {
            sentencia.setString(1, correoNuevo);
            sentencia.setInt(2, idPersonal);
            sentencia.setString(3, correoAnterior);
            sentencia.executeUpdate();
        }
    }

    private Personal convertirPersonal(ResultSet resultado)
            throws SQLException {
        return new Personal(resultado.getInt("id_tutor"),
                resultado.getString("nombre"),
                resultado.getString("apellidos"),
                resultado.getString("correo"),
                resultado.getString("rol"),
                resultado.getBoolean("estatus"));
    }

    private int insertarPersonal(Personal personal) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(
                CONSULTA_INSERTAR_PERSONAL,
                Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, personal.getNombre());
            sentencia.setString(2, personal.getApellidos());
            sentencia.setString(3, personal.getCorreo());
            sentencia.setString(4, personal.getRol());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (!llaves.next()) {
                    throw new SQLException(
                            "No se obtuvo el identificador del personal.");
                }
                return llaves.getInt(1);
            }
        }
    }

    private void insertarUsuario(String correo, String contrasenaCifrada,
            int idPersonal) throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_INSERTAR_USUARIO)) {
            sentencia.setString(1, correo);
            sentencia.setString(2, contrasenaCifrada);
            sentencia.setInt(3, idPersonal);
            sentencia.executeUpdate();
        }
    }

    private void deshacerCambios() {
        try {
            conexion.rollback();
        } catch (SQLException excepcion) {
            // Si falla, la transacción se descarta al cerrar la conexión
        }
    }

    private void restablecerConfirmacionAutomatica() {
        try {
            conexion.setAutoCommit(true);
        } catch (SQLException excepcion) {
            // La conexión se cierra al cerrar la ventana
        }
    }
}
