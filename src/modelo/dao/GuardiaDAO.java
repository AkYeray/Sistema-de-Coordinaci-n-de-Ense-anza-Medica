package modelo.dao;

import excepciones.DAOException;
import interfaz.IGuardiaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.pojo.Guardia;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Acceso a datos de las guardias en la base de datos.
 */
public class GuardiaDAO implements IGuardiaDAO {

    private static final String CONSULTA_INSERTAR_GUARDIA =
            "INSERT INTO Guardia (nombre, descripcion) VALUES (?, ?)";
    private static final String CONSULTA_EXISTE_NOMBRE =
            "SELECT 1 FROM Guardia WHERE nombre = ?";
    private static final String PREFIJO_VIOLACION_INTEGRIDAD = "23";

    private final Connection conexion;

    /**
     * Crea el acceso a datos con la conexión que se usará en las consultas.
     *
     * @param conexion conexión abierta a la base de datos
     */
    public GuardiaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    @Override
    public boolean registrar(Guardia guardia) throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_INSERTAR_GUARDIA)) {
            sentencia.setString(1, guardia.getNombre());
            sentencia.setString(2, guardia.getDescripcion());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException excepcion) {
            // Otra persona pudo registrar el mismo nombre tras la validación
            if (excepcion.getSQLState() != null && excepcion.getSQLState()
                    .startsWith(PREFIJO_VIOLACION_INTEGRIDAD)) {
                return false;
            }
            throw new DAOException("Error al registrar la guardia.",
                    excepcion);
        }
    }

    @Override
    public boolean existeGuardiaConNombre(String nombre)
            throws DAOException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(CONSULTA_EXISTE_NOMBRE)) {
            sentencia.setString(1, nombre);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException excepcion) {
            throw new DAOException("Error al verificar el nombre de la "
                    + "guardia.", excepcion);
        }
    }
}
