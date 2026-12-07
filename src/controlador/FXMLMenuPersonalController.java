package controlador;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;
import modelo.dao.AreaDAO;
import modelo.dao.CursoDAO;
import modelo.dao.EstudianteDAO;
import modelo.dao.GuardiaDAO;
import modelo.dao.InscripcionDAO;
import modelo.dao.PersonalDAO;
import modelo.pojo.Autenticacion;
import servicio.ServicioArea;
import servicio.ServicioCurso;
import servicio.ServicioEstudiante;
import servicio.ServicioGuardia;
import servicio.ServicioInscripcion;
import servicio.ServicioPersonal;
import utilidades.GestorVentanas;

/**
 * Autor: Laurencio López Martínez
 * Fecha creación: 07/12/2026
 * Descripción: Pantalla de inicio del personal con los casos de uso que le
 * corresponden.
 */
public class FXMLMenuPersonalController {

    @FXML
    private Label lblNombre;

    /**
     * Muestra los datos del personal que inició sesión.
     *
     * @param autenticacion resultado de un inicio de sesión permitido
     */
    public void inicializarInformacion(Autenticacion autenticacion) {
        lblNombre.setText("Bienvenido(a) "
                + autenticacion.getNombreCompleto());
    }

    @FXML
    private void abrirRegistrarEstudiante() {
        GestorVentanas.<FXMLRegistroEstudianteController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLRegistroEstudiante.fxml",
                "Registrar estudiante", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioEstudiante(
                                new EstudianteDAO(conexion))));
    }

    // CU-05, CU-06 y CU-07 parten de la búsqueda del estudiante, como lo
    // implementa la consulta de estudiante
    @FXML
    private void abrirConsultarEstudiante() {
        GestorVentanas.<FXMLConsultarEstudianteController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLConsultarEstudiante.fxml",
                "Buscar estudiante", (controlador, conexion) -> {
                    controlador.configurarServicios(
                            new ServicioEstudiante(
                                    new EstudianteDAO(conexion)),
                            new ServicioArea(new AreaDAO(conexion)));
                    controlador.configurarServicioPersonal(
                            new ServicioPersonal(new PersonalDAO(conexion)));
                });
    }

    @FXML
    private void abrirRegistrarCurso() {
        GestorVentanas.<FXMLRegistroCursoController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLRegistroCurso.fxml",
                "Registrar curso", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioCurso(
                                new CursoDAO(conexion))));
    }

    @FXML
    private void abrirAsignarCurso() {
        GestorVentanas.<FXMLAsignarCursoController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLAsignarCurso.fxml",
                "Asignar curso", (controlador, conexion) ->
                        controlador.configurarServicios(
                                new ServicioInscripcion(
                                        new InscripcionDAO(conexion)),
                                new ServicioEstudiante(
                                        new EstudianteDAO(conexion)),
                                new ServicioCurso(new CursoDAO(conexion))));
    }

    @FXML
    private void abrirDarDeBajaCurso() {
        GestorVentanas.<FXMLBajaCursoController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLBajaCurso.fxml",
                "Dar de baja curso", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioCurso(
                                new CursoDAO(conexion))));
    }

    @FXML
    private void abrirAsignarCalificaciones() {
        GestorVentanas.<FXMLAsignarCalificacionController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLAsignarCalificacion.fxml",
                "Asignar calificaciones", (controlador, conexion) ->
                        controlador.configurarServicios(
                                new ServicioCurso(new CursoDAO(conexion)),
                                new ServicioInscripcion(
                                        new InscripcionDAO(conexion))));
    }

    @FXML
    private void abrirRegistrarGuardia() {
        GestorVentanas.<FXMLRegistroGuardiaController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLRegistroGuardia.fxml",
                "Registrar guardia", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioGuardia(
                                new GuardiaDAO(conexion))));
    }

    @FXML
    private void abrirModificarGuardia() {
        GestorVentanas.<FXMLModificarGuardiaController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLModificarGuardia.fxml",
                "Modificar guardia", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioGuardia(
                                new GuardiaDAO(conexion))));
    }

    @FXML
    private void abrirRegistrarPersonal() {
        GestorVentanas.<FXMLRegistroPersonalController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLRegistroPersonal.fxml",
                "Registrar personal", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioPersonal(
                                new PersonalDAO(conexion))));
    }

    @FXML
    private void abrirModificarPersonal() {
        GestorVentanas.<FXMLModificarPersonalController>abrirVentanaModal(
                obtenerVentana(), "/vista/FXMLModificarPersonal.fxml",
                "Modificar personal", (controlador, conexion) ->
                        controlador.configurarServicio(new ServicioPersonal(
                                new PersonalDAO(conexion))));
    }

    @FXML
    private void cerrarSesion() {
        GestorVentanas.cerrarSesion((Stage) obtenerVentana());
    }

    private Window obtenerVentana() {
        return lblNombre.getScene().getWindow();
    }
}
