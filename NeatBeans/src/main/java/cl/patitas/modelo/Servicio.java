package cl.patitas.modelo;
public abstract class Servicio implements Cotizable {
    private final int id;
    private final String nombre;
    private final int precioBase;
    protected Servicio(int id, String nombre, int precioBase) {
        if (precioBase <= 0) throw new IllegalArgumentException("La tarifa base debe ser positiva.");
        this.id = id; this.nombre = nombre; this.precioBase = precioBase;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public int getPrecioBase() { return precioBase; }
    public int cotizar(Perro perro) { return cotizar(perro.getTalla()); }
    @Override public abstract int cotizar(Talla talla);
    @Override public String toString() { return nombre; }
}
