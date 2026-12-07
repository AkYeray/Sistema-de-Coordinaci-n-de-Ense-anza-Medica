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
    private String matriculaEstudiante;
    private Integer nrcCurso;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public Inscripcion() {
    }

    public Inscripcion(String matricula, Integer nrc, LocalDate fechaInicio,
            LocalDate fechaFin) {
        this.matriculaEstudiante = matricula;
        this.nrcCurso = nrc;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public String getMatriculaEstudiante() {
        return matriculaEstudiante;
    }

    public void setMatriculaEstudiante(String matriculaEstudiante) {
        this.matriculaEstudiante = matriculaEstudiante;
    }

    public Integer getNrcCurso() {
        return nrcCurso;
    }

    public void setNrcCurso(Integer nrcCurso) {
        this.nrcCurso = nrcCurso;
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
