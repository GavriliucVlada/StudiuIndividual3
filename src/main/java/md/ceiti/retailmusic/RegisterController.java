package md.ceiti.retailmusic;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField firstnameField;
    @FXML private TextField lastnameField;
    @FXML private DatePicker dobPicker;
    @FXML private ComboBox<String> genderBox;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Pane bubbleLayer;


    @FXML
    private void initialize() {

        BubbleBackground.addBubbles(bubbleLayer, 25);




        genderBox.getItems().addAll("Male", "Female", "Other");

        phoneField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();

            if (newText.length() > 12) return null;
            if (!newText.startsWith("+373")) return null;

            if (newText.length() > 4 && !newText.substring(3).matches("\\d*")) {
                return null;
            }

            return change;
        }));

        phoneField.setText("+373");
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|net|org|ro|md)$");
    }

    @FXML
    private void Register() {

        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
        errorAlert.setTitle("Error");
        errorAlert.setHeaderText("Invalid input");

        LocalDate dobvalue = dobPicker.getValue();

        if (usernameField.getText().isEmpty()) {
            errorAlert.setContentText("Username is required!");
            errorAlert.showAndWait();
            return;
        }

        if (firstnameField.getText().isEmpty()) {
            errorAlert.setContentText("First Name is required!");
            errorAlert.showAndWait();
            return;
        }

        if (lastnameField.getText().isEmpty()) {
            errorAlert.setContentText("Last Name is required!");
            errorAlert.showAndWait();
            return;
        }

        if (dobvalue == null) {
            errorAlert.setContentText("Date of Birth is required!");
            errorAlert.showAndWait();
            return;
        }

        if (genderBox.getValue() == null) {
            errorAlert.setContentText("Gender is required!");
            errorAlert.showAndWait();
            return;
        }

        String phone = phoneField.getText();

        if (phone.isEmpty()) {
            errorAlert.setContentText("Phone number required!");
            errorAlert.showAndWait();
            return;
        }

        if (!phone.matches("\\+373\\d{8}")) {
            errorAlert.setContentText("Phone number must be in format +373XXXXXXXX!");
            errorAlert.showAndWait();
            return;
        }

        if (emailField.getText().isEmpty()){
            errorAlert.setContentText("Email is required!");
            errorAlert.showAndWait();
            return;
        }

        if (!isValidEmail(emailField.getText())) {
            errorAlert.setContentText("Invalid email format! Expected example@gmail.com");
            errorAlert.showAndWait();
            return;
        }

        if (passwordField.getText().isEmpty()) {
            errorAlert.setContentText("Password is required!");
            errorAlert.showAndWait();
            return;
        }

        if (passwordField.getText().length() < 6) {
            errorAlert.setContentText("Password must contain at least 6 characters!");
            errorAlert.showAndWait();
            return;
        }


        String sql = "INSERT INTO public.users " +
                "(user_id, username, firstname, lastname, dateofbirth, genre, phonenumber, email, user_password) " +
                "VALUES (DEFAULT, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usernameField.getText());
            stmt.setString(2, firstnameField.getText());
            stmt.setString(3, lastnameField.getText());
            stmt.setDate(4, java.sql.Date.valueOf(dobvalue));
            stmt.setString(5, genderBox.getValue());
            stmt.setString(6, phoneField.getText());
            stmt.setString(7, emailField.getText());
            stmt.setString(8, passwordField.getText());

            stmt.executeUpdate();

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Success");
            success.setHeaderText("Account created!");
            success.setContentText("Your account has been registered successfully.");
            success.showAndWait();

            usernameField.clear();
            firstnameField.clear();
            lastnameField.clear();
            dobPicker.setValue(null);
            genderBox.setValue(null);
            if (phone.length() > 8) {
                phone = phone.substring(0, phone.length() - 8);
            } else {
                phone = "";
            }
            phoneField.setText(phone);
            emailField.clear();
            passwordField.clear();

        } catch (Exception e) {
            Alert dbError = new Alert(Alert.AlertType.ERROR);
            dbError.setTitle("Database Error");
            dbError.setHeaderText("Failed to register user");
            dbError.setContentText(e.getMessage());
            dbError.showAndWait();
        }


    }

    @FXML
    private void GoToLogIn() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/md/ceiti/retailmusic/log-in-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource("/styles/logIn.css").toExternalForm()
            );


            stage.setScene(scene);
            stage.setMinWidth(700);
            stage.setMinHeight(450);
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.setTitle("ToneCraft");
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/images/Logo.png")));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
