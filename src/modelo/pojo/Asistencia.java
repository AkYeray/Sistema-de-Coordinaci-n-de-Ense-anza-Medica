/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.pojo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author akyer
 */
public class Asistencia {
    private Integer idAsistencia;
    private String matricula;
    private int numeroRegistroCurso;
    private int identificadorArea;
    private LocalDateTime fechaHoraAsistencia;
    private LocalDateTime fechaHoraSalida;
    
    public Asistencia() {
    }

    public Asistencia(String matricula, int numeroRegistroCurso, int identificadorArea, LocalDateTime fechaHoraAsistencia, LocalDateTime fechaHoraSalida) {
        this.matricula = matricula;
        this.numeroRegistroCurso = numeroRegistroCurso;
        this.identificadorArea = identificadorArea;
        this.fechaHoraAsistencia = fechaHoraAsistencia;
        this.fechaHoraSalida = fechaHoraSalida;
    }



    public Integer getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(Integer idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    public LocalDateTime getFechaHoraAsistencia() {
        return fechaHoraAsistencia;
    }

    public void setFechaHoraAsistencia(LocalDateTime fechaHoraAsistencia) {
        this.fechaHoraAsistencia = fechaHoraAsistencia;
    }

    public LocalDateTime getFechaHoraSalida() {
        return fechaHoraSalida;
    }

    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) {
        this.fechaHoraSalida = fechaHoraSalida;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getNumeroRegistroCurso() {
        return numeroRegistroCurso;
    }

    public void setNumeroRegistroCurso(int numeroRegistroCurso) {
        this.numeroRegistroCurso = numeroRegistroCurso;
    }

    public int getIdentificadorArea() {
        return identificadorArea;
    }

    public void setIdentificadorArea(int identificadorArea) {
        this.identificadorArea = identificadorArea;
    }
        
}
