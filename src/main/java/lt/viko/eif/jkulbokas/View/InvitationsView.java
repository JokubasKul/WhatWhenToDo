package lt.viko.eif.jkulbokas.View;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import lt.viko.eif.jkulbokas.Database_files.InvitationDatabase;
import lt.viko.eif.jkulbokas.Models.Invitation;
import lt.viko.eif.jkulbokas.Models.Session;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

/**
 * Dedicated view for showing pending invitations with full BaseView layout.
 */
public class InvitationsView {

    private Stage stage;
    private BorderPane root;

    public InvitationsView(Stage stage) {
        this.stage = stage;

        VBox content = createContent();
        root = BaseView.createBaseLayout(stage, content, "Invitations");
    }

    private VBox createContent() {
        VBox root = new VBox(10);
        root.setStyle("-fx-padding: 10;");

        List<Invitation> invitations = InvitationDatabase.getUserInvitations();

        if (invitations.isEmpty()) {
            Label emptyLabel = new Label("No pending invitations");
            emptyLabel.setStyle("-fx-text-fill: #999; -fx-font-size: 14;");
            root.getChildren().add(emptyLabel);
            return root;
        }

        for (Invitation inv : invitations) {
            root.getChildren().add(createInvitationRow(inv));
        }

        return root;
    }

    private VBox createInvitationRow(Invitation inv) {
        VBox box = new VBox(5);
        box.setStyle("-fx-border-color: #ddd; -fx-border-width: 1; -fx-padding: 10; -fx-background-color: #f9f9f9;");

        Label text = new Label(inv.sender + " invited you to " + inv.team);
        text.setStyle("-fx-font-size: 13;");
        text.setWrapText(true);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button accept = new Button("\u2713 Accept");
        accept.setStyle("-fx-padding: 8 20; -fx-font-size: 12;");

        accept.setOnAction(a -> {
            InvitationDatabase.acceptInvitation(inv.id);
            SceneManager.showDashboard(stage);
        });

        Button reject = new Button("\u2717 Reject");
        reject.setStyle("-fx-padding: 8 20; -fx-font-size: 12;");

        reject.setOnAction(r -> {
            InvitationDatabase.rejectInvitation(inv.id);
            SceneManager.showInvitations(stage);
        });

        buttonBox.getChildren().addAll(accept, reject);

        box.getChildren().addAll(text, buttonBox);

        return box;
    }

    public Scene getScene() {
        return new Scene(root, 1200, 700);
    }
}