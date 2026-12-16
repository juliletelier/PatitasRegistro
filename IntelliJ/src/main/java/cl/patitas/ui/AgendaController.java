package cl.patitas.ui;
import cl.patitas.App;

import cl.patitas.modelo.*;
import cl.patitas.repositorio.AgendaRepository;
import java.io.IOException;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;

public final class AgendaController {
    @FXML private TextField buscar;
    @FXML private TableView<Cita> tabla;
    @FXML private TableColumn<Cita,String> fecha, perro, tutor, servicio, precio;
    @FXML private Button nueva, editar, eliminar;
    @FXML private Label estado, contador;
    private AgendaRepository repo;
    private final ObservableList<Cita> citas = FXCollections.observableArrayList();
    private final FilteredList<Cita> visibles = new FilteredList<>(citas);

    @FXML private void initialize() {
        columna(fecha,c -> Formato.FECHA.format(c.getInicio()));
        columna(perro,c -> c.getPerro().getNombre());
        columna(tutor,c -> c.getPerro().getTutor().getNombre());
        columna(servicio,c -> c.getServicio().getNombre());
        columna(precio,c -> Formato.pesos(c.getEstimado()));
        // El texto de fecha y precio está formateado para lectura, no para ordenar.
        fecha.setSortable(false); precio.setSortable(false);
        SortedList<Cita> ordenadas = new SortedList<>(visibles);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);
        tabla.setPlaceholder(new Label("No hay citas que mostrar."));
        editar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        eliminar.disableProperty().bind(editar.disableProperty());
        buscar.textProperty().addListener((obs, anterior, valor) -> {
            String q = valor.strip().toLowerCase(Locale.ROOT);
            visibles.setPredicate(c -> (c.getPerro().getNombre()+" "+c.getPerro().getTutor().getNombre()
                    +" "+c.getServicio().getNombre()).toLowerCase(Locale.ROOT).contains(q));
        });
        contador.textProperty().bind(javafx.beans.binding.Bindings.size(visibles).asString("%d citas visibles"));
    }
    private void columna(TableColumn<Cita,String> col, Function<Cita,String> texto) {
        col.setCellValueFactory(fila -> new ReadOnlyStringWrapper(texto.apply(fila.getValue())));
    }
    public void conectar(AgendaRepository repo) {
        this.repo = repo;
        citas.setAll(repo.listar());
        estado.setText("Agenda lista. Pulsa Nueva cita para comenzar.");
    }
    @FXML private void nueva() { formulario(null); }
    @FXML private void editar() {
        Cita seleccion = tabla.getSelectionModel().getSelectedItem();
        if (seleccion != null) formulario(seleccion);
    }
    private void formulario(Cita original) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("formulario.fxml"));
            Parent vista = loader.load();
            FormularioController ctrl = loader.getController();
            ctrl.preparar(repo, original);
            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow()); ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(new Scene(vista)); ventana.setResizable(false);
            ventana.setTitle(original == null ? "Nueva cita" : "Editar cita"); ventana.showAndWait();
            if (ctrl.getIdGuardado() != 0) {
                citas.setAll(repo.listar());
                int id = ctrl.getIdGuardado();
                tabla.getItems().stream().filter(c -> c.getId()==id).findFirst()
                     .ifPresent(c -> { tabla.getSelectionModel().select(c); tabla.scrollTo(c); });
                estado.setText("Cita " + id + " guardada en esta sesión.");
            }
        } catch (IOException ex) { estado.setText("No se pudo abrir el formulario FXML."); }

    }
    @FXML private void eliminar() {
        Cita c=tabla.getSelectionModel().getSelectedItem();
        if (c==null) return;
        Alert aviso=new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la cita de "+c.getPerro().getNombre()
            +" del "+Formato.FECHA.format(c.getInicio())+"?", ButtonType.CANCEL, ButtonType.OK);
        aviso.initOwner(tabla.getScene().getWindow()); aviso.setHeaderText("Eliminar cita");
        if (aviso.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK) return;
        try {
            repo.eliminar(c.getId());
            citas.remove(c);
            estado.setText("Cita eliminada. El bloque vuelve a estar disponible.");
        } catch (IllegalArgumentException ex) { estado.setText(ex.getMessage()); }
    }
}
