package md.ceiti.retailmusic;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlloader = new FXMLLoader(getClass().getResource("log-in-view.fxml"));
        Scene scene = new Scene(fxmlloader.load(), 400, 600);
        scene.getStylesheets().add(getClass().getResource("/styles/logIn.css").toExternalForm());

        stage.setMinWidth(700);
        stage.setMinHeight(450);
        stage.setTitle("ToneCraft");
        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/Logo.png")));
        stage.show();
    }

    public static void main(String[] args){
        launch();
    }
}
