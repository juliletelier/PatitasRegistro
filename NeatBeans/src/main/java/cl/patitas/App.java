package cl.patitas;
import cl.patitas.datos.*;
import cl.patitas.repositorio.AgendaRepository;
import cl.patitas.ui.AgendaController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;
import java.io.IOException;

public final class App extends Application {
    @Override public void start(Stage stage) throws IOException {
        AgendaRepository repo = new AgendaRepository(new AgendaEnMemoria());
        FXMLLoader loader = new FXMLLoader(App.class.getResource("agenda.fxml"));
        Parent raiz = loader.load();
        AgendaController ctrl = loader.getController();
        stage.setTitle("Patitas · Agenda de práctica");
        stage.setScene(new Scene(raiz, 990, 590));
        stage.setMinWidth(820); stage.setMinHeight(480);
        stage.show(); ctrl.conectar(repo);
    }
    public static void main(String[] args) { launch(args); }
}
