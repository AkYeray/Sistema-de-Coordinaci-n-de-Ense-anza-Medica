package servicio;

import excepciones.DAOException;
import interfaz.IGuardiaDAO;
import java.util.List;
import modelo.pojo.Guardia;
import utilidades.ValidadorCampos;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Reglas de negocio para el registro, la búsqueda y la
 * modificación de guardias.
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
        validarDatos(guardia);
        if (accesoDatosGuardia.existeGuardiaConNombre(guardia.getNombre())
                || !accesoDatosGuardia.registrar(guardia)) {
            throw new IllegalArgumentException(MENSAJE_GUARDIA_DUPLICADA);
        }
    }

    /**
     * Busca las guardias por nombre para modificarlas.
     *
     * @param nombre texto capturado en la búsqueda
     * @return las guardias cuyo nombre contiene el texto
     * @throws IllegalArgumentException si no se escribió un nombre
     * @throws DAOException si no es posible consultar la base de datos
     */
    public List<Guardia> buscarGuardias(String nombre) throws DAOException {
        String nombreNormalizado = ValidadorCampos.normalizarTexto(nombre);
        if (nombreNormalizado.isEmpty()) {
            throw new IllegalArgumentException(
                    "Escribe el nombre de la guardia a buscar.");
        }
        return accesoDatosGuardia.buscarPorNombre(nombreNormalizado);
    }

    /**
     * Valida y guarda los cambios de una guardia registrada.
     *
     * @param guardia guardia con los datos modificados
     * @throws IllegalArgumentException si hay campos vacíos, inválidos o
     * el nombre lo usa otra guardia
     * @throws DAOException si no es posible acceder a la base de datos
     */
    public void actualizarGuardia(Guardia guardia) throws DAOException {
        validarDatos(guardia);
        ValidadorCampos.exigirObjetoNoNulo(guardia.getIdGuardia(),
                "idGuardia");
        if (accesoDatosGuardia.existeOtraGuardiaConNombre(
                guardia.getNombre(), guardia.getIdGuardia())
                || !accesoDatosGuardia.actualizar(guardia)) {
            throw new IllegalArgumentException(MENSAJE_GUARDIA_DUPLICADA);
        }
    }

    // Normaliza los textos de la guardia para guardarlos sin espacios extra
    private void validarDatos(Guardia guardia) {
        ValidadorCampos.exigirObjetoNoNulo(guardia, "guardia");
        String nombre = ValidadorCampos.normalizarTexto(guardia.getNombre());
        String descripcion = ValidadorCampos.normalizarTexto(
                guardia.getDescripcion());
        if (!esTextoValido(nombre, LONGITUD_MAXIMA_NOMBRE)
                || !esTextoValido(descripcion,
                        LONGITUD_MAXIMA_DESCRIPCION)) {
            throw new IllegalArgumentException(MENSAJE_DATOS_INVALIDOS);
        }
        guardia.setNombre(nombre);
        guardia.setDescripcion(descripcion);
    }

    private boolean esTextoValido(String texto, int longitudMaxima) {
        return !texto.isEmpty() && texto.length() <= longitudMaxima;
    }
}
