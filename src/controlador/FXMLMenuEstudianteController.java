package controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;
import modelo.dao.AsistenciaDAO;
import modelo.dao.EstudianteDAO;
import modelo.dao.InscripcionDAO;
import modelo.pojo.Autenticacion;
import modelo.pojo.Estudiante;
import servicio.ServicioAsistencia;
import servicio.ServicioEstudiante;
import servicio.ServicioInscripcion;
import utilidades.GestorVentanas;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Pantalla de inicio del estudiante con los casos de uso que le
 * corresponden.
 */
public class FXMLMenuEstudianteController {

    @FXML
    private Label lblNombre;
    @FXML
    private Label lblMatricula;

    private String matricula;

    /**
     * Muestra los datos del estudiante que inició sesión.
     *
     * @param autenticacion resultado de un inicio de sesión permitido
     */
    public void inicializarInformacion(Autenticacion autenticacion) {
        matricula = autenticacion.getUsuario().getMatricula();
        lblNombre.setText("Bienvenido(a) "
                + autenticacion.getNombreCompleto());
        lblMatricula.setText("Matrícula: " + matricula);
    }

    @FXML
    private void abrirRegistrarAsistencia() {
        GestorVentanas.<FXMLRegistrarAsistenciaController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLRegistrarAsistencia.fxml",
                "Registrar asistencia", (controlador, conexion) -> {
                    EstudianteDAO estudianteDAO = new EstudianteDAO(conexion);
                    Estudiante estudiante = new ServicioEstudiante(
                            estudianteDAO).consultarEstudiantePorMatricula(
                                    matricula);
                    controlador.configurarServicio(new ServicioAsistencia(
                            new AsistenciaDAO(conexion), estudianteDAO));
                    controlador.cargarEstudiante(estudiante);
                });
    }

    @FXML
    private void abrirMisCursos() {
        GestorVentanas.<FXMLMisCursosController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLMisCursos.fxml", "Mis cursos",
                (controlador, conexion) -> controlador.cargarCursos(
                        new ServicioInscripcion(
                                new InscripcionDAO(conexion)), matricula));
    }

    @FXML
    private void cerrarSesion() {
        GestorVentanas.cerrarSesion((Stage) obtenerVentana());
    }

    private Window obtenerVentana() {
        return lblNombre.getScene().getWindow();
    }
}
