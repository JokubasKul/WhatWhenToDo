package lt.viko.eif.jkulbokas.View;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lt.viko.eif.jkulbokas.Database_files.UserDatabase;
import lt.viko.eif.jkulbokas.Models.Session;


public class LoginView {

    private Stage stage;

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {

        VBox root = new VBox(10);

        TextField email = new TextField();
        email.setPromptText("Email");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Label error = new Label();

        Button login = new Button("Login");
        Button signup = new Button("Sign up");

        login.setOnAction(e -> {
            int userId = UserDatabase.login(email.getText(), password.getText());

            if (userId != -1) {
                Session.setUser(userId);
                SceneManager.showDashboard(stage);
            } else {
                error.setText("Invalid credentials");
            }
        });

        signup.setOnAction(e ->
                SceneManager.showSignup(stage)
        );

        root.getChildren().addAll(email, password, login, signup, error);

        return new Scene(root, 300, 250);
    }
}
