package cl.patitas.datos;
import cl.patitas.modelo.*;
import java.util.List;
public interface AgendaDao {
    List<Cita> listar();
    List<Perro> perros();
    List<Servicio> servicios();
    int insertar(Cita cita);
    void actualizar(Cita cita);
    void eliminar(int id);
}
