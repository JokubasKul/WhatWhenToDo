package lt.viko.eif.jkulbokas.View;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lt.viko.eif.jkulbokas.Database_files.UserDatabase;

public class SignupView {

    private Stage stage;

    public SignupView(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {

        VBox root = new VBox(10);

        TextField name = new TextField();
        name.setPromptText("Username");

        TextField email = new TextField();
        email.setPromptText("Email");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Label msg = new Label();

        Button create = new Button("Create account");

        create.setOnAction(e -> {

            boolean success = UserDatabase.signup(
                    name.getText(),
                    email.getText(),
                    password.getText()
            );

            msg.setText(success ? "Account created!" : "Error");

            if (success) { //If signup is successful, the user will be sent to login, else there will be an error
                SceneManager.showLogin(stage);
            }
        });

        root.getChildren().addAll(name, email, password, create, msg);

        return new Scene(root, 300, 300);
    }
}