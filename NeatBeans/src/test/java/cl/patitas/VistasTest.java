package cl.patitas;
import cl.patitas.ui.*;
import cl.patitas.datos.AgendaEnMemoria;
import cl.patitas.repositorio.AgendaRepository;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import cl.patitas.modelo.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class VistasTest {
    @BeforeAll static void iniciar() throws Exception {
        CountDownLatch listo=new CountDownLatch(1);
        Platform.startup(listo::countDown);
        assertTrue(listo.await(15,TimeUnit.SECONDS));
    }
    @AfterAll static void terminar() { Platform.exit(); }
    @Test void cargaEInyectaAmbasVistas() throws Exception {
        FutureTask<Boolean> tarea=new FutureTask<>(()->{
            FXMLLoader agenda=new FXMLLoader(App.class.getResource("agenda.fxml"));
            Parent a=agenda.load();
            assertInstanceOf(AgendaController.class,agenda.getController());
            assertEquals(5,((TableView<?>)agenda.getNamespace().get("tabla")).getColumns().size());
            assertTrue(((Button)agenda.getNamespace().get("editar")).isDisabled());
            FXMLLoader f=new FXMLLoader(App.class.getResource("formulario.fxml"));
            Parent b=f.load();
            assertInstanceOf(FormularioController.class,f.getController());
            assertEquals(9,((ComboBox<?>)f.getNamespace().get("horas")).getItems().size());
            ((Button) f.getNamespace().get("guardar")).fire();
            assertTrue(((Label) f.getNamespace().get("error")).getText().contains("perro"));
            var repo = new AgendaRepository(new AgendaEnMemoria());
            AgendaController principal = agenda.getController();
            principal.conectar(repo);
            assertFalse(((Button)agenda.getNamespace().get("nueva")).isDisabled());
            FormularioController formulario = f.getController();
            formulario.preparar(repo, null);
            // Un Stage sin mostrar proporciona al controlador la misma escena que usa al guardar.
            var ventana = new javafx.stage.Stage();
            ventana.setScene(new javafx.scene.Scene(b));
            assertTrue(repo.perros().isEmpty());
            assertFalse(((MenuButton)f.getNamespace().get("registrados")).isVisible());
            var perro = (TextField)f.getNamespace().get("nombrePerro");
            var tutor = (TextField)f.getNamespace().get("nombreTutor");
            assertTrue(perro.getText().isEmpty() && tutor.getText().isEmpty());
            perro.setText(" Nube "); tutor.setText(" Ana Soto ");
            ((ComboBox<?>)f.getNamespace().get("talla")).getSelectionModel().select(1);
            ((ComboBox<?>)f.getNamespace().get("servicios")).getSelectionModel().selectFirst();
            ((ComboBox<?>)f.getNamespace().get("horas")).getSelectionModel().selectFirst();
            ((Button)f.getNamespace().get("guardar")).fire();
            assertTrue(formulario.getIdGuardado() > 0);
            principal.conectar(repo);
            var tabla = (TableView<?>)agenda.getNamespace().get("tabla");
            var buscar = (TextField)agenda.getNamespace().get("buscar");
            assertEquals(1,tabla.getItems().size());
            buscar.setText("roco");
            assertTrue(tabla.getItems().isEmpty());
            buscar.setText("soto");
            assertEquals(1,tabla.getItems().size());
            assertEquals("Nube",repo.perros().get(0).getNombre());
            assertEquals("Ana Soto",repo.perros().get(0).getTutor().getNombre());
            FXMLLoader segunda = new FXMLLoader(App.class.getResource("formulario.fxml"));
            var otraVentana = new javafx.stage.Stage();
            otraVentana.setScene(new javafx.scene.Scene(segunda.load()));
            ((FormularioController)segunda.getController()).preparar(repo,null);
            var campos=segunda.getNamespace();
            var menu=(MenuButton)campos.get("registrados");
            assertTrue(menu.isVisible());
            assertEquals("",((TextField)campos.get("nombrePerro")).getText());
            menu.getItems().get(1).fire();
            assertEquals("Nube",((TextField)campos.get("nombrePerro")).getText());
            menu.getItems().get(0).fire();
            ((TextField)campos.get("nombrePerro")).setText("Sol");
            ((TextField)campos.get("nombreTutor")).setText("Violeta");
            ((ComboBox<?>)campos.get("talla")).getSelectionModel().selectFirst();
            ((Button)campos.get("cancelar")).fire();
            assertEquals(1,repo.perros().size()); assertEquals(1,repo.listar().size());
            return a!=null && b!=null;
        });
        Platform.runLater(tarea); assertTrue(tarea.get(15,TimeUnit.SECONDS));
    }
}
