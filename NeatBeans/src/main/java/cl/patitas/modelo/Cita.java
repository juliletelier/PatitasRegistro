package cl.patitas.modelo;
import java.time.LocalDateTime;
import java.util.Objects;
public final class Cita {
    private final int id;
    private final Perro perro;
    private final Servicio servicio;
    private final LocalDateTime inicio;
    public Cita(int id, Perro perro, Servicio servicio, LocalDateTime inicio) {
        this.id = id; this.perro = Objects.requireNonNull(perro); this.servicio = Objects.requireNonNull(servicio);
        this.inicio = Objects.requireNonNull(inicio);
        if (inicio.getHour() < 9 || inicio.getHour() > 17 || inicio.getMinute() != 0 ||
                inicio.getSecond() != 0 || inicio.getNano() != 0)
            throw new IllegalArgumentException("Selecciona una hora en punto entre las 09:00 y las 17:00.");
    }
    public int getId() { return id; }
    public Perro getPerro() { return perro; }
    public Servicio getServicio() { return servicio; }
    public LocalDateTime getInicio() { return inicio; }
    public int getEstimado() { return servicio.cotizar(perro); }
}
