package cl.patitas.repositorio;
import cl.patitas.datos.AgendaDao;
import cl.patitas.modelo.*;
import java.time.*;
import java.util.*;

public final class AgendaRepository {
    private final AgendaDao dao;
    private final Clock reloj;
    public AgendaRepository(AgendaDao dao) { this(dao, Clock.systemDefaultZone()); }
    public AgendaRepository(AgendaDao dao, Clock reloj) { this.dao = dao; this.reloj = reloj; }
    public List<Cita> listar() { return dao.listar(); }
    public List<Perro> perros() { return dao.perros(); }
    public List<Servicio> servicios() { return dao.servicios(); }
    public int guardar(Cita cita) {
        if (!cita.getInicio().isAfter(LocalDateTime.now(reloj)))
            throw new IllegalArgumentException("La cita debe quedar en un bloque futuro.");
        if (cita.getId() == 0) return dao.insertar(cita);
        dao.actualizar(cita);
        return cita.getId();
    }
    public void eliminar(int id) { dao.eliminar(id); }
}
