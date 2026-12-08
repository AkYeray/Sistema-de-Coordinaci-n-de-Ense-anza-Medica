package servicio;

import excepciones.DAOException;
import interfaz.IGuardiaDAO;
import java.util.List;
import modelo.pojo.Guardia;
import utilidades.ValidadorCampos;

public class ServicioGuardia {

    public static final int LONGITUD_MAXIMA_NOMBRE = 50;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 255;
    private static final String MENSAJE_DATOS_INVALIDOS =
            "Existen campos vacíos o con datos inválidos";
    private static final String MENSAJE_GUARDIA_DUPLICADA =
            "Ya existe una guardia con ese nombre";

    private final IGuardiaDAO accesoDatosGuardia;

    public ServicioGuardia(IGuardiaDAO accesoDatosGuardia) {
        ValidadorCampos.exigirObjetoNoNulo(accesoDatosGuardia,
                "accesoDatosGuardia");
        this.accesoDatosGuardia = accesoDatosGuardia;
    }

    public void registrarGuardia(Guardia guardia) throws DAOException {
        validarDatos(guardia);
        if (accesoDatosGuardia.existeGuardiaConNombre(guardia.getNombre())
                || !accesoDatosGuardia.registrar(guardia)) {
            throw new IllegalArgumentException(MENSAJE_GUARDIA_DUPLICADA);
        }
    }

    public List<Guardia> buscarGuardias(String nombre) throws DAOException {
        if (ValidadorCampos.estaVacio(nombre)) {
            throw new IllegalArgumentException(
                    "Escribe el nombre de la guardia a buscar.");
        }
        return accesoDatosGuardia.buscarPorNombre(
                ValidadorCampos.normalizarTexto(nombre));
    }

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

    private void validarDatos(Guardia guardia) {
        ValidadorCampos.exigirObjetoNoNulo(guardia, "guardia");
        String nombre = ValidadorCampos.normalizarTexto(guardia.getNombre());
        String descripcion = ValidadorCampos.normalizarTexto(
                guardia.getDescripcion());
        if (!ValidadorCampos.esTextoValido(nombre, LONGITUD_MAXIMA_NOMBRE)
                || !ValidadorCampos.esTextoValido(descripcion,
                        LONGITUD_MAXIMA_DESCRIPCION)) {
            throw new IllegalArgumentException(MENSAJE_DATOS_INVALIDOS);
        }
        guardia.setNombre(nombre);
        guardia.setDescripcion(descripcion);
    }
}
