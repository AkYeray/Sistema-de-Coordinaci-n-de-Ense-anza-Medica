package servicio;

import excepciones.DAOException;
import interfaz.IPersonalDAO;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import modelo.pojo.Personal;
import utilidades.Utilidades;
import utilidades.ValidadorCampos;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Reglas de negocio para el registro, la búsqueda y la
 * modificación del personal y de su cuenta de acceso.
 */
public class ServicioPersonal {

    /** Longitud máxima del nombre y de los apellidos. */
    public static final int LONGITUD_MAXIMA_NOMBRE = 100;
    /** Longitud máxima del correo, que también es el nombre de usuario. */
    public static final int LONGITUD_MAXIMA_CORREO = 100;
    /** Roles que puede tener el personal. */
    public static final List<String> ROLES = Collections.unmodifiableList(
            Arrays.asList("Administrativo", "Tutor", "Coordinadora"));

    private static final Pattern PATRON_CORREO = Pattern.compile(
            "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    // Se omiten caracteres parecidos (0/O, 1/l/I) para dictarla sin errores
    private static final String CARACTERES_CONTRASENA =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LONGITUD_CONTRASENA = 10;
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Existen campos vacíos o con datos inválidos";
    private static final String MENSAJE_CORREO_DUPLICADO =
            "Ya existe una cuenta registrada con este correo";

    private final IPersonalDAO accesoDatosPersonal;
    private final SecureRandom generadorAleatorio = new SecureRandom();

    /**
     * Crea el servicio con el acceso a datos del personal.
     *
     * @param accesoDatosPersonal acceso a datos del personal
     */
    public ServicioPersonal(IPersonalDAO accesoDatosPersonal) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosPersonal,
                "accesoDatosPersonal");
        this.accesoDatosPersonal = accesoDatosPersonal;
    }

    /**
     * Valida y registra al personal con una cuenta de acceso activa cuyo
     * usuario es el correo y cuya contraseña es temporal.
     *
     * @param personal personal con nombre, apellidos, correo y rol
     * @return la contraseña temporal sin cifrar, para entregarla al personal
     * @throws IllegalArgumentException si hay campos vacíos, inválidos o el
     * correo ya está registrado
     * @throws DAOException si no es posible acceder a la base de datos
     */
    public String registrarPersonal(Personal personal) throws DAOException {
        validarDatos(personal);
        if (accesoDatosPersonal.existeCorreo(personal.getCorreo())) {
            throw new IllegalArgumentException(MENSAJE_CORREO_DUPLICADO);
        }
        String contrasenaTemporal = generarContrasenaTemporal();
        if (!accesoDatosPersonal.registrar(personal,
                Utilidades.generarCifradoSHA256(contrasenaTemporal))) {
            throw new IllegalArgumentException(MENSAJE_CORREO_DUPLICADO);
        }
        return contrasenaTemporal;
    }

    /**
     * Busca al personal por nombre, apellidos o correo para modificarlo.
     *
     * @param criterio texto capturado en la búsqueda
     * @return el personal que coincide con el criterio
     * @throws IllegalArgumentException si no se escribió un criterio
     * @throws DAOException si no es posible consultar la base de datos
     */
    public List<Personal> buscarPersonal(String criterio)
            throws DAOException {
        String criterioNormalizado = ValidadorCampos.normalizarTexto(
                criterio);
        if (criterioNormalizado.isEmpty()) {
            throw new IllegalArgumentException(
                    "Escribe el nombre o correo del personal a buscar.");
        }
        return accesoDatosPersonal.buscarPorNombreOCorreo(
                criterioNormalizado);
    }

    /**
     * Obtiene los tutores que se pueden asignar a un estudiante.
     *
     * @return el personal activo con rol Tutor, ordenado por apellidos
     * @throws DAOException si no es posible consultar la base de datos
     */
    public List<Personal> obtenerTutores() throws DAOException {
        return accesoDatosPersonal.obtenerTutoresActivos();
    }

    /**
     * Valida y guarda los cambios del personal.
     *
     * @param personal personal con los datos modificados
     * @param correoAnterior correo que tenía antes de la modificación
     * @throws IllegalArgumentException si hay campos vacíos, inválidos o el
     * correo lo usa otra cuenta
     * @throws DAOException si no es posible acceder a la base de datos
     */
    public void actualizarPersonal(Personal personal, String correoAnterior)
            throws DAOException {
        validarDatos(personal);
        ValidadorCampos.exigirObjetoNoNulo(personal.getIdPersonal(),
                "idPersonal");
        if (accesoDatosPersonal.existeOtroCorreo(personal.getCorreo(),
                personal.getIdPersonal())
                || !accesoDatosPersonal.actualizar(personal,
                        correoAnterior)) {
            throw new IllegalArgumentException(MENSAJE_CORREO_DUPLICADO);
        }
    }

    /**
     * Indica si el correo tiene un formato válido.
     *
     * @param correo correo capturado
     * @return true si el formato es válido
     */
    public static boolean esCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo).matches();
    }

    // Normaliza los textos para guardarlos sin espacios extra
    private void validarDatos(Personal personal) {
        ValidadorCampos.exigirObjetoNoNulo(personal, "personal");
        String nombre = ValidadorCampos.normalizarTexto(personal.getNombre());
        String apellidos = ValidadorCampos.normalizarTexto(
                personal.getApellidos());
        // En minúsculas, el usuario para iniciar sesión es predecible
        String correo = ValidadorCampos.normalizarTexto(
                personal.getCorreo()).toLowerCase();
        if (!esTextoValido(nombre, LONGITUD_MAXIMA_NOMBRE)
                || !esTextoValido(apellidos, LONGITUD_MAXIMA_NOMBRE)
                || correo.length() > LONGITUD_MAXIMA_CORREO
                || !esCorreoValido(correo)
                || !ROLES.contains(personal.getRol())) {
            throw new IllegalArgumentException(MENSAJE_DATOS_INVALIDOS);
        }
        personal.setNombre(nombre);
        personal.setApellidos(apellidos);
        personal.setCorreo(correo);
    }

    private boolean esTextoValido(String texto, int longitudMaxima) {
        return !texto.isEmpty() && texto.length() <= longitudMaxima;
    }

    private String generarContrasenaTemporal() {
        StringBuilder contrasena = new StringBuilder(LONGITUD_CONTRASENA);
        for (int i = 0; i < LONGITUD_CONTRASENA; i++) {
            contrasena.append(CARACTERES_CONTRASENA.charAt(
                    generadorAleatorio.nextInt(
                            CARACTERES_CONTRASENA.length())));
        }
        return contrasena.toString();
    }
}
