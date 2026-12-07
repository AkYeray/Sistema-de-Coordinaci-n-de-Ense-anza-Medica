package servicio;

import excepciones.DAOException;
import interfaz.IGuardiaDAO;
import modelo.pojo.Guardia;
import utilidades.ValidadorCampos;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Reglas de negocio para el registro de guardias.
 */
public class ServicioGuardia {

    /** Longitud máxima del nombre, igual a la columna de la base de datos. */
    public static final int LONGITUD_MAXIMA_NOMBRE = 50;
    /** Longitud máxima de la descripción, igual a la columna. */
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Existen campos vacíos o con datos inválidos";
    private static final String MENSAJE_GUARDIA_DUPLICADA =
            "Ya existe una guardia con ese nombre";

    private final IGuardiaDAO accesoDatosGuardia;

    /**
     * Crea el servicio con el acceso a datos de guardias.
     *
     * @param accesoDatosGuardia acceso a datos de guardias
     */
    public ServicioGuardia(IGuardiaDAO accesoDatosGuardia) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosGuardia,
                "accesoDatosGuardia");
        this.accesoDatosGuardia = accesoDatosGuardia;
    }

    /**
     * Valida y registra una nueva guardia.
     *
     * @param guardia guardia con nombre y descripción capturados
     * @throws IllegalArgumentException si hay campos vacíos, inválidos o
     * el nombre ya está registrado
     * @throws DAOException si no es posible acceder a la base de datos
     */
    public void registrarGuardia(Guardia guardia) throws DAOException {
        ValidadorCampos.exigirObjetoNoNulo(guardia, "guardia");
        String nombre = ValidadorCampos.normalizarTexto(guardia.getNombre());
        String descripcion = ValidadorCampos.normalizarTexto(
                guardia.getDescripcion());
        // FA-02
        if (!esTextoValido(nombre, LONGITUD_MAXIMA_NOMBRE)
                || !esTextoValido(descripcion,
                        LONGITUD_MAXIMA_DESCRIPCION)) {
            throw new IllegalArgumentException(MENSAJE_DATOS_INVALIDOS);
        }
        guardia.setNombre(nombre);
        guardia.setDescripcion(descripcion);
        // FA-03
        if (accesoDatosGuardia.existeGuardiaConNombre(nombre)
                || !accesoDatosGuardia.registrar(guardia)) {
            throw new IllegalArgumentException(MENSAJE_GUARDIA_DUPLICADA);
        }
    }

    private boolean esTextoValido(String texto, int longitudMaxima) {
        return !texto.isEmpty() && texto.length() <= longitudMaxima;
    }
}
