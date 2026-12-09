package cl.duoc.ecoprint;

import cl.duoc.ecoprint.controller.MainController;
import cl.duoc.ecoprint.dao.ClienteDAOImpl;
import cl.duoc.ecoprint.dao.OrdenDAOImpl;
import cl.duoc.ecoprint.repository.EcoPrintRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/ecoprint/view/MainView.fxml"));
        Parent root = loader.load();

        EcoPrintRepository repository = new EcoPrintRepository(new OrdenDAOImpl(), new ClienteDAOImpl());
        MainController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root, 900, 560);
        primaryStage.setTitle("EcoPrint - Gestión de Órdenes de Impresión");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}