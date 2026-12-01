/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *  Autor: Jhonatan Yeray Hernandez RIvera
 *  Fecha de creacion: 01/12/2026
 *  Descripcion: Clase que permite realizar la conexion a la base de datos
 */
public class ConexionBaseDatos {
    private static final Properties  propiedades = new Properties();

    static  {
        try{
            InputStream input = ConexionBaseDatos.class.getResourceAsStream
        ("basedeDatos.properties");
            if(input == null){
                throw new RuntimeException("Error: No se encontró el archivo");
            }
            propiedades.load(input);
        }catch(IOException excepcion){
            excepcion.printStackTrace();
        }
    }
    public static Connection obtenerConexion() throws SQLException{
        try {
            Class.forName(propiedades.getProperty("db.driver"));
            return DriverManager.getConnection
        (propiedades.getProperty("db.url"),
                propiedades.getProperty("db.user"),
                propiedades.getProperty("db.password"));
        } catch (ClassNotFoundException ex) {
            throw new SQLException("No se encontró el driver de MySQL: " 
                    + ex.getMessage());
        }
    }
}

