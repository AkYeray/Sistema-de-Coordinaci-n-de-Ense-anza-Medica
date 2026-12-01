/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.pojo;

/**
 *
 * @author akyer
 */
public class Usuario {
    private Integer idUsuario;
    private String username;
    private String password;
    private String tipoUsuario;
    private String matricula;
    private Integer idTutor;

    public Usuario() {
    }

    public Usuario(Integer idUsuario, String username,
                   String password, String tipoUsuario,
                   String matricula, Integer idTutor) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.password = password;
        this.tipoUsuario = tipoUsuario;
        this.matricula = matricula;
        this.idTutor = idTutor;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Integer getIdTutor() {
        return idTutor;
    }

    public void setIdTutor(Integer idTutor) {
        this.idTutor = idTutor;
    }
    
}
