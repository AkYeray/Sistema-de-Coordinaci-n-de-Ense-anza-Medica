package modelo.pojo;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 01/12/2026
 * Descripción: Resultado de un intento de inicio de sesión.
 */
public class Autenticacion {

    private final boolean accesoPermitido;
    private final String mensaje;
    private final Usuario usuario;
    private final String nombreCompleto;

    public Autenticacion(boolean accesoPermitido, String mensaje,
            Usuario usuario, String nombreCompleto) {
        this.accesoPermitido = accesoPermitido;
        this.mensaje = mensaje;
        this.usuario = usuario;
        this.nombreCompleto = nombreCompleto;
    }

    public boolean isAccesoPermitido() {
        return accesoPermitido;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }
}
