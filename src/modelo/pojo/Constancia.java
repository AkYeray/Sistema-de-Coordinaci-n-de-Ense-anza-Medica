/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.pojo;

/**
 *
 * @author akyer
 */
public class Constancia {
    private Integer idConstancia;
    private Boolean estadoValidacion;
    private String matricula;
    private Integer nrc;

    public Constancia() {
    }

    public Constancia(Integer idConstancia, Boolean estadoValidacion,
                      String matricula, Integer nrc) {
        this.idConstancia = idConstancia;
        this.estadoValidacion = estadoValidacion;
        this.matricula = matricula;
        this.nrc = nrc;
    }

    public Integer getIdConstancia() {
        return idConstancia;
    }

    public void setIdConstancia(Integer idConstancia) {
        this.idConstancia = idConstancia;
    }

    public Boolean getEstadoValidacion() {
        return estadoValidacion;
    }

    public void setEstadoValidacion(Boolean estadoValidacion) {
        this.estadoValidacion = estadoValidacion;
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
    
    
}
