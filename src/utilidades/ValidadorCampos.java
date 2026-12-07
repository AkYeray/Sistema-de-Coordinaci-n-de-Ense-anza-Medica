package utilidades;

import java.time.LocalDate;

public class ValidadorCampos {
    
    private ValidadorCampos() {
    }

    public static String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public static boolean estaVacio(String valor) {
        return normalizarTexto(valor).isEmpty();
    }

    public static boolean esTextoValido(String valor, int longitudMaxima) {
        String textoNormalizado = normalizarTexto(valor);
        return !textoNormalizado.isEmpty()
                && textoNormalizado.length() <= longitudMaxima;
    }

    public static void exigirTextoObligatorio(String valor, String nombreCampo) {
        if (estaVacio(valor)) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio.");
        }
    }

    public static void exigirLongitudMaxima(String valor, int longitudMaxima, String nombreCampo) {
        if (valor != null && valor.length() > longitudMaxima) {
            throw new IllegalArgumentException(
                    "El campo '" + nombreCampo + "' no puede exceder los " + longitudMaxima + " caracteres."
            );
        }
    }

    public static void exigirTextoRequeridoConLimite(String valor, int longitudMaxima, String nombreCampo) {
        String textoNormalizado = normalizarTexto(valor);
        exigirTextoObligatorio(textoNormalizado, nombreCampo);
        exigirLongitudMaxima(textoNormalizado, longitudMaxima, nombreCampo);
    }

    public static void exigirObjetoNoNulo(Object objeto, String nombreObjeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto '" + nombreObjeto + "' no puede ser nulo.");
        }
    }

    public static void exigirRangoFechasValido(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String nombreFechaInicio,
        String nombreFechaFin) {
        exigirObjetoNoNulo(fechaInicio, nombreFechaInicio);
        exigirObjetoNoNulo(fechaFin, nombreFechaFin);

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                "La '" + nombreFechaFin + "' no puede ser anterior a la '" + nombreFechaInicio + "'."
            );
        }
    }
}