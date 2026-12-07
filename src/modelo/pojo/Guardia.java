/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.pojo;

/**
 *
 * @author akyer
 */
public class Guardia {
    private Integer idGuardia;
    private String nombre;
    private String descripcion;

    public Guardia() {
    }

    public Guardia(Integer idGuardia, String nombre, String descripcion) {
        this.idGuardia = idGuardia;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Integer getIdGuardia() {
        return idGuardia;
    }

    public void setIdGuardia(Integer idGuardia) {
        this.idGuardia = idGuardia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

}