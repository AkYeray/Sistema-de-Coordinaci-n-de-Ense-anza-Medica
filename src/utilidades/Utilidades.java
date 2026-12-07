package utilidades;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import javafx.scene.control.Alert;

public class Utilidades {
    private static final String CARACTERES_CONTRASENA =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LONGITUD_CONTRASENA = 10;
    private static final SecureRandom GENERADOR_ALEATORIO = new SecureRandom();

    public static String generarCifradoSHA256(String dato) throws RuntimeException{  
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(dato.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            
            for(byte b: hash){
                String hexadecimal = Integer.toHexString(0xff & b);
                if(hexadecimal.length() == 1){
                    hexString.append('0');
                }
                
                hexString.append(hexadecimal);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException | UnsupportedEncodingException e) {
            throw new RuntimeException("Error al cifrar la informacion");
        }
    }

    /**
     * Muestra una alerta y espera a que el usuario la cierre.
     *
     * @param titulo título de la ventana
     * @param contenido mensaje para el usuario
     * @param tipo tipo de alerta
     */
    public static void mostrarAlertaSimple(String titulo, String contenido,
            Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    public static String generarContrasenaTemporal() {
        StringBuilder contrasena = new StringBuilder(LONGITUD_CONTRASENA);
        for (int i = 0; i < LONGITUD_CONTRASENA; i++) {
            contrasena.append(CARACTERES_CONTRASENA.charAt(
                    GENERADOR_ALEATORIO.nextInt(
                            CARACTERES_CONTRASENA.length())));
        }
        return contrasena.toString();
    }
}
