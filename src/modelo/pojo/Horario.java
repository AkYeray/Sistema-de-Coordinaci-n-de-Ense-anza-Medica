/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.pojo;

import java.time.LocalDateTime;

/**
 *
 * @author akyer
 */
public class Horario {
    private Integer idHorario;
    private Integer dia;
    private LocalDateTime entrada;
    private LocalDateTime salida;

    public Horario() {
    }

    public Horario(Integer idHorario, Integer dia, LocalDateTime entrada, LocalDateTime salida) {
        this.idHorario = idHorario;
        this.dia = dia;
        this.entrada = entrada;
        this.salida = salida;
    }

    public Integer getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(Integer idHorario) {
        this.idHorario = idHorario;
    }

    public Integer getDia() {
        return dia;
    }

    public void setDia(Integer dia) {
        this.dia = dia;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public void setEntrada(LocalDateTime entrada) {
        this.entrada = entrada;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public void setSalida(LocalDateTime salida) {
        this.salida = salida;
    }
    
}
