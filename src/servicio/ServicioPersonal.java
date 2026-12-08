package servicio;

import excepciones.DAOException;
import interfaz.IPersonalDAO;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import modelo.pojo.Personal;
import utilidades.Utilidades;
import utilidades.ValidadorCampos;

public class ServicioPersonal {

    public static final int LONGITUD_MAXIMA_NOMBRE = 100;
    public static final int LONGITUD_MAXIMA_CORREO = 100;
    public static final List<String> ROLES = Collections.unmodifiableList(
            Arrays.asList("Administrativo", "Tutor", "Coordinadora"));

    private static final String PATRON_NOMBRE = "[\\p{L} ]+";
    private static final Pattern PATRON_CORREO = Pattern.compile(
            "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Existen campos vacíos o con datos inválidos";
    private static final String MENSAJE_CORREO_DUPLICADO =
            "Ya existe una cuenta registrada con este correo";

    private final IPersonalDAO accesoDatosPersonal;

    public ServicioPersonal(IPersonalDAO accesoDatosPersonal) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosPersonal,
                "accesoDatosPersonal");
        this.accesoDatosPersonal = accesoDatosPersonal;
    }

    public String registrarPersonal(Personal personal) throws DAOException {
        validarDatos(personal);
        if (accesoDatosPersonal.existeCorreo(personal.getCorreo())) {
            throw new IllegalArgumentException(MENSAJE_CORREO_DUPLICADO);
        }
        String contrasenaTemporal = Utilidades.generarContrasenaTemporal();
        if (!accesoDatosPersonal.registrar(personal,
                Utilidades.generarCifradoSHA256(contrasenaTemporal))) {
            throw new IllegalArgumentException(MENSAJE_CORREO_DUPLICADO);
        }
        return contrasenaTemporal;
    }

    public List<Personal> buscarPersonal(String criterio)
            throws DAOException {
        if (ValidadorCampos.estaVacio(criterio)) {
            throw new IllegalArgumentException(
                    "Escribe el nombre o correo del personal a buscar.");
        }
        return accesoDatosPersonal.buscarPorNombreOCorreo(
                ValidadorCampos.normalizarTexto(criterio));
    }

    public List<Personal> obtenerTutores() throws DAOException {
        return accesoDatosPersonal.obtenerTutoresActivos();
    }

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

    public static boolean esNombreValido(String nombre) {
        return nombre != null && nombre.matches(PATRON_NOMBRE);
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo).matches();
    }

    private void validarDatos(Personal personal) {
        ValidadorCampos.exigirObjetoNoNulo(personal, "personal");
        String nombre = ValidadorCampos.normalizarTexto(personal.getNombre());
        String apellidos = ValidadorCampos.normalizarTexto(
                personal.getApellidos());
        String correo = ValidadorCampos.normalizarTexto(
                personal.getCorreo()).toLowerCase();
        if (!ValidadorCampos.esTextoValido(nombre, LONGITUD_MAXIMA_NOMBRE)
                || !ValidadorCampos.esTextoValido(apellidos,
                        LONGITUD_MAXIMA_NOMBRE)
                || !ValidadorCampos.esTextoValido(correo,
                        LONGITUD_MAXIMA_CORREO)
                || !esNombreValido(nombre)
                || !esNombreValido(apellidos)
                || !esCorreoValido(correo)
                || !ROLES.contains(personal.getRol())) {
            throw new IllegalArgumentException(MENSAJE_DATOS_INVALIDOS);
        }
        personal.setNombre(nombre);
        personal.setApellidos(apellidos);
        personal.setCorreo(correo);
    }
}
