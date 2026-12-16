package cl.patitas;
import cl.patitas.modelo.*;
import cl.patitas.datos.AgendaDao;
import cl.patitas.repositorio.AgendaRepository;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AgendaTest {
    private final Tutor ana = new Tutor(1,"Ana Soto");
    private final Perro luna = new Perro(1,"Luna",Talla.MEDIANA,ana);
    private final Servicio bano = new Bano(1,"Baño",10000);
    private final LocalDateTime manana = LocalDateTime.of(2030,1,2,9,0);

    @Test void dosSubtiposCotizanConReglasDistintas() {
        List<Servicio> servicios=List.of(bano,new Corte(2,"Corte",14000));
        assertEquals(List.of(12000,18000),servicios.stream().map(s->s.cotizar(luna)).toList());
        assertEquals(10000,bano.cotizar(Talla.PEQUENA));
        assertEquals(22000,servicios.get(1).cotizar(Talla.GRANDE));
    }
    @Test void limitesDeLaJornada() {
        assertDoesNotThrow(()->new Cita(0,luna,bano,manana.withHour(17)));
        for (LocalDateTime hora : List.of(manana.withHour(8),manana.withHour(18),manana.withMinute(30)))
            assertThrows(IllegalArgumentException.class,()->new Cita(0,luna,bano,hora));
    }
    @Test void noAdmitePrecioBaseCero() {
        assertThrows(IllegalArgumentException.class,()->new Bano(1,"Baño",0));
    }
    // Doble de prueba que registra llamadas. Nunca se usa para persistir datos de la aplicación.
    static final class Espia implements AgendaDao {
        int altas, cambios, idEliminado;
        public List<Cita> listar(){return List.of();}
        public List<Perro> perros(){return List.of();}
        public List<Servicio> servicios(){return List.of();}
        public int insertar(Cita c){altas++; return 37;}
        public void actualizar(Cita c){cambios++;}
        public void eliminar(int id){idEliminado=id;}
    }
    private AgendaRepository repo(Espia dao) {
        return new AgendaRepository(dao,Clock.fixed(Instant.parse("2030-01-01T12:00:00Z"),ZoneOffset.UTC));
    }
    @Test void rechazaElPasadoAntesDeEscribir() {
        Espia espia=new Espia();
        assertThrows(IllegalArgumentException.class,()->repo(espia).guardar(new Cita(0,luna,bano,manana.minusDays(1))));
        assertEquals(0,espia.altas);
    }
    @Test void altaEdicionYEliminacionUsanElContrato() {
        Espia espia=new Espia(); AgendaRepository repo=repo(espia);
        int id=repo.guardar(new Cita(0,luna,bano,manana));
        assertEquals(37,id);
        assertEquals(id,repo.guardar(new Cita(id,luna,bano,manana.plusHours(1))));
        repo.eliminar(id);
        assertAll(()->assertEquals(1,espia.altas),()->assertEquals(1,espia.cambios),()->assertEquals(id,espia.idEliminado));
    }
}
