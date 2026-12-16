package cl.patitas;
import cl.patitas.datos.AgendaEnMemoria;
import cl.patitas.modelo.*;
import cl.patitas.repositorio.AgendaRepository;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MemoriaTest {
    private final AgendaRepository agenda = new AgendaRepository(new AgendaEnMemoria(),
        Clock.fixed(Instant.parse("2030-01-01T08:00:00Z"), ZoneOffset.UTC));
    private final LocalDateTime hora = LocalDate.of(2030,1,2).atTime(10,0);
    private Perro nuevo(String nombre) { return new Perro(0,nombre,Talla.MEDIANA,new Tutor(0,"Ana Soto")); }
    private Cita cita(int id, Perro p, int servicio, LocalDateTime inicio) {
        return new Cita(id,p,agenda.servicios().get(servicio),inicio);
    }
    @Test void inicioVacioYRegistroConPrimeraCita() {
        assertTrue(agenda.perros().isEmpty()); assertTrue(agenda.listar().isEmpty());
        agenda.guardar(cita(0,nuevo("Toby"),0,hora));
        assertEquals(1,agenda.perros().size()); assertTrue(agenda.perros().get(0).getId()>0);
        assertEquals("Toby",agenda.listar().get(0).getPerro().getNombre());
        assertEquals(12000,agenda.listar().get(0).getEstimado());
    }
    @Test void conflictoOFechaPasadaNoRegistranOtroPerro() {
        agenda.guardar(cita(0,nuevo("Toby"),0,hora));
        assertThrows(IllegalArgumentException.class,()->agenda.guardar(cita(0,nuevo("Otro"),1,hora)));
        assertThrows(IllegalArgumentException.class,()->agenda.guardar(cita(0,nuevo("Otro"),1,hora.minusDays(2))));
        assertEquals(1,agenda.perros().size()); assertEquals(1,agenda.listar().size());
    }
    @Test void dosPerrosConElMismoNombreTienenFichasDistintas() {
        agenda.guardar(cita(0,nuevo("Toby"),0,hora));
        agenda.guardar(cita(0,nuevo("Toby"),0,hora.plusHours(1)));
        assertEquals(2,agenda.perros().size());
        assertNotEquals(agenda.perros().get(0).getId(),agenda.perros().get(1).getId());
    }
    @Test void reutilizarEditarYEliminarMantieneLaFichaDuranteLaSesion() {
        int id=agenda.guardar(cita(0,nuevo("Toby"),0,hora));
        Perro ficha=agenda.perros().get(0);
        int otro=agenda.guardar(cita(0,ficha,1,hora.plusHours(1)));
        Perro editado=new Perro(ficha.getId(),"Tobi",Talla.GRANDE,ficha.getTutor());
        assertThrows(IllegalArgumentException.class,()->agenda.guardar(cita(id,editado,1,hora.plusHours(1))));
        assertEquals("Toby",agenda.perros().get(0).getNombre());
        agenda.guardar(cita(id,editado,1,hora));
        assertEquals(1,agenda.perros().size());
        assertTrue(agenda.listar().stream().allMatch(c->c.getPerro().getNombre().equals("Tobi") && c.getEstimado()==22000));
        agenda.eliminar(id); agenda.eliminar(otro);
        assertTrue(agenda.listar().isEmpty()); assertEquals(1,agenda.perros().size());
        assertTrue(new AgendaEnMemoria().perros().isEmpty());
    }
}
