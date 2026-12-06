/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utilidades;

/**
 *
 * @author akyer
 */
public class ValidadorCampos {
    
    private ValidadorCampos() {
    }

    public static String normalizarTexto(String texto) {
        return texto == null ? "" : texto.trim();
    }

    public static void exigirTextoObligatorio(String valor, String nombreCampo) {
        if (normalizarTexto(valor).isEmpty()) {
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

}
