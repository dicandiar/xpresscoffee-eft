package cl.duoc.xpresscoffee;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class App extends Application {
    public void start(Stage stage)throws Exception {
        Scene scene = new Scene(FXMLLoader.load(getClass().getResource("view/main-view.fxml")), 950, 560);
        stage.setTitle("XpressCoffee | Inventario");
        stage.setScene(scene);
        stage.show();
    }
    // Sistema XpressCoffee - Evaluacion Final Transversal
    //PROBANDO NUEVAMENTE
}
