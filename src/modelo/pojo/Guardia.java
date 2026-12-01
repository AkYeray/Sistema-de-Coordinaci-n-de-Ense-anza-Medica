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
    private String zonaDeGuardia;
    private String matricula;
    private Integer idArea;
    private Integer idHorario;

    public Guardia() {
    }

    public Guardia(Integer idGuardia, String zonaDeGuardia,
                   String matricula, Integer idArea,
                   Integer idHorario) {
        this.idGuardia = idGuardia;
        this.zonaDeGuardia = zonaDeGuardia;
        this.matricula = matricula;
        this.idArea = idArea;
        this.idHorario = idHorario;
    }

    public Integer getIdGuardia() {
        return idGuardia;
    }

    public void setIdGuardia(Integer idGuardia) {
        this.idGuardia = idGuardia;
    }

    public String getZonaDeGuardia() {
        return zonaDeGuardia;
    }

    public void setZonaDeGuardia(String zonaDeGuardia) {
        this.zonaDeGuardia = zonaDeGuardia;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }

    public Integer getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(Integer idHorario) {
        this.idHorario = idHorario;
    }
    
}
