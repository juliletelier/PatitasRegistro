package cl.patitas.modelo;
public final class Tutor {
    private final int id;
    private final String nombre;
    public Tutor(int id, String nombre) { this.id = id; this.nombre = nombre; }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
}
