package lt.viko.eif.jkulbokas.View;

import javafx.scene.Parent;
import lt.viko.eif.jkulbokas.Database_files.TeamDatabase;
import lt.viko.eif.jkulbokas.Models.Team;
import lt.viko.eif.jkulbokas.Models.Session;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

/**
 * View for listing and creating teams.
 * Shows teams the user is a member of (NOT personal tasks team or org teams)
 */
public class TeamsView {

    private VBox root = new VBox(10);
    private VBox teamsList = new VBox(5);
    private Stage stage;

    public TeamsView(Stage stage) {
        this.stage = stage;
        root.setStyle("-fx-padding: 10;");

        Label title = new Label("My Teams");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        VBox createSection = createTeamSection();

        teamsList.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-width: 1;");

        root.getChildren().addAll(title, createSection, teamsList);

        loadTeams();
    }

    private VBox createTeamSection() {
        VBox section = new VBox(10);
        section.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-padding: 10; -fx-border-radius: 5;");

        Label createLabel = new Label("Create Team");
        createLabel.setStyle("-fx-font-weight: bold;");

        HBox inputBox = new HBox(10);

        TextField teamNameInput = new TextField();
        teamNameInput.setPromptText("Team name");
        teamNameInput.setPrefWidth(300);

        Button createBtn = new Button("Create");
        createBtn.setStyle("-fx-padding: 5 20;");

        Label resultLabel = new Label();

        createBtn.setOnAction(e -> {
            String name = teamNameInput.getText().trim();

            if (name.isEmpty()) {
                resultLabel.setText("\u2717 Team name cannot be empty");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            TeamDatabase.createTeam(name);
            teamNameInput.clear();

            resultLabel.setText("\u2713 Team created");
            resultLabel.setStyle("-fx-text-fill: green;");

            try {
                Thread.sleep(500);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }

            loadTeams();
        });

        inputBox.getChildren().addAll(teamNameInput, createBtn);
        section.getChildren().addAll(createLabel, inputBox, resultLabel);

        return section;
    }

    private void loadTeams() {
        teamsList.getChildren().clear();

        List<Team> teams = TeamDatabase.getUserTeams(Session.getUser());

        if (teams.isEmpty()) {
            Label emptyLabel = new Label("No teams. Create one to get started!");
            emptyLabel.setStyle("-fx-text-fill: #999;");
            teamsList.getChildren().add(emptyLabel);
        }

        for (Team t : teams) {
            teamsList.getChildren().add(createTeamRow(t));
        }
    }

    private HBox createTeamRow(Team t) {
        HBox row = new HBox(15);
        row.setStyle("-fx-padding: 10; -fx-border-color: #eeeeee; -fx-border-width: 0 0 1 0;");
        row.setAlignment(Pos.CENTER_LEFT);

        String prefix = t.isLeader() ? "\u2b50 " : "";
        Label nameLabel = new Label(prefix + t.name);
        nameLabel.setStyle("-fx-font-size: 14; -fx-min-width: 250;");

        Button tasksBtn = new Button("Tasks");
        tasksBtn.setStyle("-fx-padding: 5 15;");
        tasksBtn.setOnAction(e -> SceneManager.showTeamTasks(stage, t.id));

        Button membersBtn = new Button("Members");
        membersBtn.setStyle("-fx-padding: 5 15;");
        membersBtn.setOnAction(e -> showTeamMembersDialog(t.id, null));

        Button deleteBtn = new Button("\u2717 Delete");
        deleteBtn.setStyle("-fx-padding: 5 15; -fx-text-fill: white; -fx-background-color: #ff4444;");
        deleteBtn.setVisible(t.isLeader());
        deleteBtn.setManaged(t.isLeader());

        deleteBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Team");
            confirm.setHeaderText("Delete \"" + t.name + "\"?");
            confirm.setContentText("This will delete the team and all its tasks. This cannot be undone.");

            confirm.showAndWait().ifPresent(response -> {
                if (response == javafx.scene.control.ButtonType.OK) {
                    TeamDatabase.deleteTeam(t.id);
                    loadTeams();
                }
            });
        });

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(nameLabel, spacer, tasksBtn, membersBtn, deleteBtn);

        return row;
    }

    private void showTeamMembersDialog(int teamId, Integer orgId) {
        javafx.stage.Stage dialog = new javafx.stage.Stage();
        dialog.setTitle("Team Members");
        dialog.setWidth(600);
        dialog.setHeight(500);

        VBox content = (VBox) new TeamMembersView(teamId, orgId).getView();
        javafx.scene.Scene scene = new javafx.scene.Scene(content);
        dialog.setScene(scene);
        dialog.show();
    }

    public Parent getView() {
        return root;
    }
}