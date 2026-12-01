/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.pojo;

import java.time.LocalDate;

/**
 *
 * @author akyer
 */
public class Inscripcion {
    private String matricula;
    private Integer nrc;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public Inscripcion() {
    }

    public Inscripcion(String matricula, Integer nrc, LocalDate fechaInicio,
            LocalDate fechaFin) {
        this.matricula = matricula;
        this.nrc = nrc;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Integer getNrc() {
        return nrc;
    }

    public void setNrc(Integer nrc) {
        this.nrc = nrc;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }
    
}
