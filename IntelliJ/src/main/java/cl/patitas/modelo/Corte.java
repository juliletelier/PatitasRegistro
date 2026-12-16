package cl.patitas.modelo;
public final class Corte extends Servicio {
    public Corte(int id, String nombre, int precioBase) { super(id, nombre, precioBase); }
    @Override public int cotizar(Talla talla) { return getPrecioBase() + 4000 * talla.getTramo(); }
}
