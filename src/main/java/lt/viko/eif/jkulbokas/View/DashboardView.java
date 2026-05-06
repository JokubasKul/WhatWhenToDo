package lt.viko.eif.jkulbokas.View;

import javafx.scene.layout.*;
import lt.viko.eif.jkulbokas.Database_files.InvitationDatabase;
import lt.viko.eif.jkulbokas.Database_files.TeamDatabase;
import lt.viko.eif.jkulbokas.Models.Invitation;
import lt.viko.eif.jkulbokas.Models.Session;
import lt.viko.eif.jkulbokas.Models.Team;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.util.List;

public class DashboardView {

    private Stage stage;
    private BorderPane root = new BorderPane();
    private StackPane content = new StackPane();

    public DashboardView(Stage stage) {
        this.stage = stage;

        root.setLeft(createSidebar());
        root.setTop(createTopbar());
        root.setCenter(content);

        showPersonalTasks();
    }

    public Scene getScene() {
        return new Scene(root, 1200, 700);
    }

    private HBox createTopbar() {
        HBox top = new HBox(15);
        top.setStyle("-fx-padding: 10; -fx-background-color: #2c3e50;");
        top.setAlignment(Pos.CENTER_RIGHT);

        Button invites = new Button("\ud83d\udce8 Invites");
        invites.setStyle("-fx-padding: 8 15; -fx-font-size: 12;");

        invites.setOnAction(e -> {
            SceneManager.showInvitations(stage);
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

    private VBox createSidebar() {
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

        personal.setOnAction(e -> showPersonalTasks());
        teams.setOnAction(e -> showTeams());
        orgs.setOnAction(e -> showOrganisations());

        sidebar.getChildren().addAll(appTitle, personal, teams, orgs);

        return sidebar;
    }

    private void showPersonalTasks() {
        Team personalTeam = TeamDatabase.getPersonalTeam(Session.getUser());

        if (personalTeam != null) {
            content.getChildren().setAll(new TaskView(stage, personalTeam.id, true).getView());
        } else {
            System.err.println("ERROR: Personal team not found for user " + Session.getUser());
            Label error = new Label("ERROR: Personal team not found");
            error.setStyle("-fx-text-fill: red; -fx-font-size: 14;");
            content.getChildren().setAll(error);
        }
    }

    private void showTeams() {
        List<Team> teams = TeamDatabase.getUserTeams(Session.getUser());

        content.getChildren().setAll(new TeamsView(stage).getView());
    }

    private void showOrganisations() {
        content.getChildren().setAll(new OrganisationsView(stage).getView());
    }
}