package cl.patitas.modelo;
public enum Talla {
    PEQUENA("Pequeña", 0), MEDIANA("Mediana", 1), GRANDE("Grande", 2);
    private final String nombre;
    private final int tramo;
    Talla(String nombre, int tramo) { this.nombre = nombre; this.tramo = tramo; }
    public int getTramo() { return tramo; }
    @Override public String toString() { return nombre; }
}
