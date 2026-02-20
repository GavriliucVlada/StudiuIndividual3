package md.ceiti.retailmusic;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LogInController {

    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
    @FXML private Pane bubbleLayer;


    @FXML
    private void initialize(){
        BubbleBackground.addBubbles(bubbleLayer, 25);
    }

    @FXML
    private void Create(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/ceiti/retailmusic/register-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource("/styles/register.css").toExternalForm()
            );

            stage.setMinWidth(700);
            stage.setMinHeight(450);
            stage.setScene(scene);
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.setTitle("ToneCraft");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/Logo.png")));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void Log() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Error");
            alert.setHeaderText("Missing Fields");
            alert.setContentText("Please enter both username and password.");
            alert.showAndWait();
            return;
        }

        String sql = "SELECT * FROM public.users WHERE username = ? AND user_password = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User loggedInUser = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("dateofbirth"),
                        rs.getString("genre"),
                        rs.getString("phonenumber"),
                        rs.getString("email"),
                        rs.getString("user_password")
                );


                int userId = rs.getInt("user_id"); // presupunem că ai coloana user_id în DB
                CurrentUser.login(loggedInUser, userId);

                openHomePage();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Error");
                alert.setHeaderText("Invalid Credentials");
                alert.setContentText("Username or password is incorrect.");
                alert.showAndWait();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Failed to connect to database");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }


    private void openHomePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/ceiti/retailmusic/home-view.fxml"));
            Parent root = loader.load();

            Home homeController = loader.getController();
            homeController.setUsername(CurrentUser.getUsername());

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(getClass().getResource("/styles/home.css").toExternalForm());

            stage.setMinWidth(700);
            stage.setMinHeight(450);
            stage.setScene(scene);
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.setTitle("ToneCraft");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/Logo.png")));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
