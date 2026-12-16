package cl.patitas.modelo;
public final class Perro {
    private final int id;
    private final String nombre;
    private final Talla talla;
    private final Tutor tutor;
    public Perro(int id, String nombre, Talla talla, Tutor tutor) {
        this.id = id; this.nombre = nombre; this.talla = talla; this.tutor = tutor;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public Talla getTalla() { return talla; }
    public Tutor getTutor() { return tutor; }
    @Override public String toString() { return nombre + " · " + tutor.getNombre() + " (" + talla + ")"; }
}
