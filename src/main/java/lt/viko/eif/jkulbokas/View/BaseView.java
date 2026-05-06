package lt.viko.eif.jkulbokas.View;

import javafx.scene.layout.*;
import lt.viko.eif.jkulbokas.Database_files.InvitationDatabase;
import lt.viko.eif.jkulbokas.Models.Invitation;
import lt.viko.eif.jkulbokas.Models.Session;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import java.util.List;

/**
 * Base layout wrapper for all views.
 * Provides consistent sidebar + topbar + content area.
 */
public class BaseView {

    public static BorderPane createBaseLayout(Stage stage, Parent content, String title) {
        BorderPane root = new BorderPane();

        root.setLeft(createSidebar(stage));
        root.setTop(createTopbar(stage));

        VBox contentWrapper = new VBox(10);
        contentWrapper.setStyle("-fx-padding: 10;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        contentWrapper.getChildren().addAll(titleLabel, content);
        VBox.setVgrow(content, Priority.ALWAYS);

        root.setCenter(contentWrapper);

        return root;
    }

    private static VBox createSidebar(Stage stage) {
        VBox sidebar = new VBox(15);
        sidebar.setStyle("-fx-padding: 15; -fx-background-color: #34495e; -fx-border-color: #2c3e50; -fx-border-width: 0 1 0 0;");
        sidebar.setPrefWidth(180);

        Label appTitle = new Label("WhatWhenToDo");
        appTitle.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white;");

        Button personal = new Button("\ud83d\udccb Personal");
        Button teams = new Button("\ud83d\udc65 Teams");
        Button orgs = new Button("\ud83c\udfe2 Organisations");

        personal.setMaxWidth(Double.MAX_VALUE);
        teams.setMaxWidth(Double.MAX_VALUE);
        orgs.setMaxWidth(Double.MAX_VALUE);

        personal.setStyle("-fx-padding: 10; -fx-font-size: 12;");
        teams.setStyle("-fx-padding: 10; -fx-font-size: 12;");
        orgs.setStyle("-fx-padding: 10; -fx-font-size: 12;");

        personal.setOnAction(e -> SceneManager.showDashboard(stage));
        teams.setOnAction(e -> SceneManager.showDashboard(stage));
        orgs.setOnAction(e -> SceneManager.showDashboard(stage));

        sidebar.getChildren().addAll(appTitle, personal, teams, orgs);

        return sidebar;
    }

    private static HBox createTopbar(Stage stage) {
        HBox top = new HBox(15);
        top.setStyle("-fx-padding: 10; -fx-background-color: #2c3e50;");
        top.setAlignment(Pos.CENTER_RIGHT);

        Button invites = new Button("\ud83d\udce8 Invites");
        invites.setStyle("-fx-padding: 8 15; -fx-font-size: 12;");

        invites.setOnAction(e -> {
            VBox box = new VBox(10);
            box.setStyle("-fx-padding: 10;");

            List<Invitation> invitations = InvitationDatabase.getUserInvitations();

            if (invitations.isEmpty()) {
                Label noInvites = new Label("No pending invitations");
                noInvites.setStyle("-fx-text-fill: #666;");
                box.getChildren().add(noInvites);
            } else {
                for (Invitation inv : invitations) {
                    Label text = new Label(inv.sender + " invited you to " + inv.team);
                    text.setWrapText(true);

                    Button accept = new Button("\u2713 Accept");
                    Button reject = new Button("\u2717 Reject");

                    accept.setStyle("-fx-padding: 5 10;");
                    reject.setStyle("-fx-padding: 5 10;");

                    accept.setOnAction(a -> {
                        InvitationDatabase.acceptInvitation(inv.id);
                        SceneManager.showDashboard(stage);
                    });

                    reject.setOnAction(r -> {
                        InvitationDatabase.rejectInvitation(inv.id);
                        SceneManager.showDashboard(stage);
                    });

                    HBox buttonBox = new HBox(10);
                    buttonBox.getChildren().addAll(accept, reject);

                    VBox inviteItem = new VBox(5);
                    inviteItem.setStyle("-fx-border-color: #ddd; -fx-border-width: 1; -fx-padding: 8;");
                    inviteItem.getChildren().addAll(text, buttonBox);

                    box.getChildren().add(inviteItem);
                }
            }

            ScrollPane scroll = new ScrollPane(box);
            scroll.setFitToWidth(true);
            SceneManager.showInvitations(stage);//scroll
        });

        Button userBtn = new Button("\ud83d\udc64 Logout");
        userBtn.setStyle("-fx-padding: 8 15; -fx-font-size: 12;");

        userBtn.setOnAction(e -> {
            Session.setUser(-1);
            SceneManager.showLogin(stage);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        top.getChildren().addAll(spacer, invites, userBtn);

        return top;
    }
}