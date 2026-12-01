/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utilidades;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javafx.scene.control.Alert;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Clase de apoyo para metodos que seran de utilidad y reciclados
 *  en el sistema
 */
public class Utilidades {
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
}
