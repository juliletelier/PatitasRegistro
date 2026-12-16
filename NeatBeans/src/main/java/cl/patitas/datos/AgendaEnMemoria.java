package cl.patitas.datos;

import cl.patitas.modelo.*;
import java.util.*;

public final class AgendaEnMemoria implements AgendaDao {
    private final Map<Integer, Perro> fichas = new LinkedHashMap<>();
    private final Map<Integer, Cita> citas = new LinkedHashMap<>();
    private final List<Servicio> servicios = List.of(new Bano(1, "Baño", 10000), new Corte(2, "Corte", 14000));
    private int siguienteCita = 1, siguientePerro = 1;

    @Override public List<Perro> perros() { return List.copyOf(fichas.values()); }
    @Override public List<Servicio> servicios() { return servicios; }
    @Override public List<Cita> listar() {
        return citas.values().stream().sorted(Comparator.comparing(Cita::getInicio)).toList();
    }
    private void comprobarBloque(Cita propuesta) {
        for (Cita c : citas.values()) {
            if (c.getId() != propuesta.getId() && c.getInicio().equals(propuesta.getInicio()))
                throw new IllegalArgumentException("Esa hora ya está reservada. Elige otro bloque.");
        }
    }
    private static Cita conFicha(int id, Cita c, Perro ficha) {
        return new Cita(id, ficha, c.getServicio(), c.getInicio());
    }
    private Perro registrar(Perro datos) {
        if (datos.getId() != 0 && !fichas.containsKey(datos.getId()))
            throw new IllegalArgumentException("No se encontró la ficha de este perro.");
        int id = datos.getId() == 0 ? siguientePerro++ : datos.getId();
        Tutor tutor = new Tutor(id, datos.getTutor().getNombre());
        Perro ficha = new Perro(id, datos.getNombre(), datos.getTalla(), tutor);
        fichas.put(id, ficha);
        // Las citas de un mismo perro comparten los datos actuales de su ficha.
        citas.replaceAll((clave, c) -> c.getPerro().getId() == id ? conFicha(clave, c, ficha) : c);
        return ficha;
    }
    @Override public int insertar(Cita cita) {
        comprobarBloque(cita);
        Perro ficha = registrar(cita.getPerro());
        int id = siguienteCita++;
        citas.put(id, conFicha(id, cita, ficha));
        return id;
    }
    @Override public void actualizar(Cita cita) {
        int id = cita.getId();
        if (!citas.containsKey(id)) throw new IllegalArgumentException("La cita ya no existe.");
        comprobarBloque(cita);
        Perro ficha = registrar(cita.getPerro());
        citas.put(id, conFicha(id, cita, ficha));
    }
    @Override public void eliminar(int id) {
        if (citas.remove(id) == null) throw new IllegalArgumentException("La cita ya no existe.");
    }
}
