package interfaz;

import excepciones.DAOException;
import java.util.List;
import modelo.pojo.Horario;

public interface IHorarioDAO {
    void insertar(Horario horario) throws DAOException;

    void actualizar(Horario horario) throws DAOException;

    void eliminar(Integer idHorario) throws DAOException;

    Horario buscarPorId(Integer idHorario)
            throws DAOException;

    List<Horario> buscarPorDia(Integer dia)
            throws DAOException;

    List<Horario> listarTodos()
            throws DAOException;
}
