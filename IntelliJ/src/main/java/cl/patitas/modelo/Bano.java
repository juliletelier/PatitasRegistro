package cl.patitas.modelo;
public final class Bano extends Servicio {
    public Bano(int id, String nombre, int precioBase) { super(id, nombre, precioBase); }
    @Override public int cotizar(Talla talla) { return getPrecioBase() + 2000 * talla.getTramo(); }
}
