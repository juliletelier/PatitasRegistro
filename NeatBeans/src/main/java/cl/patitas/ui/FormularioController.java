package cl.patitas.ui;

import cl.patitas.modelo.*;
import cl.patitas.repositorio.AgendaRepository;
import java.time.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public final class FormularioController {
    @FXML private TextField nombrePerro, nombreTutor;
    @FXML private MenuButton registrados;
    @FXML private ComboBox<Talla> talla;
    @FXML private ComboBox<Servicio> servicios;
    @FXML private ComboBox<LocalTime> horas;
    @FXML private DatePicker dia;
    @FXML private Label total, error, titulo, detalle;
    private AgendaRepository repo;
    private int idPerro, idOriginal, idGuardado;

    @FXML private void initialize() {
        dia.setEditable(false);
        talla.getItems().setAll(Talla.values());
        for (int h=9; h<=17; h++) horas.getItems().add(LocalTime.of(h,0));
        talla.valueProperty().addListener((o,a,b)->cotizar());
        servicios.valueProperty().addListener((o,a,b)->cotizar());
    }
    public void preparar(AgendaRepository repo, Cita cita) {
        this.repo=repo;
        servicios.getItems().setAll(repo.servicios());
        var fichas = repo.perros();
        boolean ofrecerFichas = cita == null && !fichas.isEmpty();
        registrados.setVisible(ofrecerFichas); registrados.setManaged(ofrecerFichas);
        if (ofrecerFichas) {
            MenuItem nuevo = new MenuItem("Registrar otro perro");
            nuevo.setOnAction(e -> mostrarFicha(null)); registrados.getItems().add(nuevo);
            for (Perro p : fichas) {
                MenuItem item = new MenuItem(p + " · ficha " + p.getId());
                item.setOnAction(e -> mostrarFicha(p)); registrados.getItems().add(item);
            }
        }
        if (cita == null) {
            mostrarFicha(null); dia.setValue(LocalDate.now().plusDays(1));
        } else {
            idOriginal=cita.getId(); titulo.setText("Editar cita " + idOriginal);
            mostrarFicha(cita.getPerro()); servicios.setValue(cita.getServicio());
            dia.setValue(cita.getInicio().toLocalDate()); horas.setValue(cita.getInicio().toLocalTime());
        }
    }
    private void mostrarFicha(Perro p) {
        idPerro = p == null ? 0 : p.getId();
        nombrePerro.setText(p == null ? "" : p.getNombre());
        nombreTutor.setText(p == null ? "" : p.getTutor().getNombre());
        talla.setValue(p == null ? null : p.getTalla());
        detalle.setText(p == null ? "El perro se registrará cuando guardes la cita."
                : "Los cambios de esta ficha se aplican a las citas del mismo perro.");
        error.setText("");
    }
    private void cotizar() {
        total.setText(talla.getValue()==null || servicios.getValue()==null ? "—" :
                Formato.pesos(servicios.getValue().cotizar(talla.getValue())));
    }
    @FXML private void guardar() {
        if (nombrePerro.getText().isBlank()) { error.setText("Escribe el nombre del perro."); nombrePerro.requestFocus(); return; }
        if (nombreTutor.getText().isBlank()) { error.setText("Escribe el nombre del tutor."); nombreTutor.requestFocus(); return; }
        if (talla.getValue()==null) { error.setText("Selecciona la talla del perro."); return; }
        if (servicios.getValue()==null) { error.setText("Selecciona un servicio."); return; }
        if (dia.getValue()==null || horas.getValue()==null) { error.setText("Selecciona el día y la hora de la cita."); return; }
        try {
            Tutor tutor = new Tutor(idPerro, nombreTutor.getText().strip());
            Perro perro = new Perro(idPerro, nombrePerro.getText().strip(), talla.getValue(), tutor);
            Cita cita = new Cita(idOriginal, perro, servicios.getValue(), LocalDateTime.of(dia.getValue(), horas.getValue()));
            idGuardado = repo.guardar(cita); cerrar();
        } catch (IllegalArgumentException ex) { error.setText(ex.getMessage()); }
    }
    public int getIdGuardado() { return idGuardado; }
    @FXML private void cerrar() { ((Stage)dia.getScene().getWindow()).close(); }
}
