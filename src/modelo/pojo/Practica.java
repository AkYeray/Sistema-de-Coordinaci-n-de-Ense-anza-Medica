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
public class Practica {
    private Integer idPractica;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Boolean evaluacion;
    private String matricula;
    private Integer idHorario;
    private Integer idArea;

    public Practica() {
    }

    public Practica(Integer idPractica, LocalDate fechaInicio,
                    LocalDate fechaFin, Boolean evaluacion,
                    String matricula, Integer idHorario, Integer idArea) {
        this.idPractica = idPractica;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.evaluacion = evaluacion;
        this.matricula = matricula;
        this.idHorario = idHorario;
        this.idArea = idArea;
    }

    public Integer getIdPractica() {
        return idPractica;
    }

    public void setIdPractica(Integer idPractica) {
        this.idPractica = idPractica;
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

    public Boolean getEvaluacion() {
        return evaluacion;
    }

    public void setEvaluacion(Boolean evaluacion) {
        this.evaluacion = evaluacion;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Integer getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(Integer idHorario) {
        this.idHorario = idHorario;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }
    
}
