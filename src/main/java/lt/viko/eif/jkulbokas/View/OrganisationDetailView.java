package lt.viko.eif.jkulbokas.View;

import lt.viko.eif.jkulbokas.Database_files.OrganisationDatabase;
import lt.viko.eif.jkulbokas.Database_files.TeamDatabase;
import lt.viko.eif.jkulbokas.Database_files.UserDatabase;
import lt.viko.eif.jkulbokas.Models.Member;
import lt.viko.eif.jkulbokas.Models.Organisation;
import lt.viko.eif.jkulbokas.Models.Team;
import lt.viko.eif.jkulbokas.Models.Session;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class OrganisationDetailView {

    private BorderPane root;
    private int orgId;
    private Stage stage;

    public OrganisationDetailView(Stage stage, int orgId) {
        this.stage = stage;
        this.orgId = orgId;

        //Wrap with BaseView
        root = BaseView.createBaseLayout(stage, createContent(), "Organisation");
    }

    private Parent createContent() {
        VBox content = new VBox(10);
        content.setStyle("-fx-padding: 10;");

        //Tabs for Teams / Members
        VBox teamsSection = createTeamsSection();
        VBox membersSection = createMembersSection();

        HBox tabs = new HBox(10);
        Button teamsTab = new Button("Teams");
        Button membersTab = new Button("Members");

        teamsTab.setStyle("-fx-padding: 8 20; -fx-font-size: 12;");
        membersTab.setStyle("-fx-padding: 8 20; -fx-font-size: 12;");

        teamsSection.setVisible(true);
        membersSection.setVisible(false);

        teamsTab.setOnAction(e -> {
            teamsSection.setVisible(true);
            membersSection.setVisible(false);
        });

        membersTab.setOnAction(e -> {
            teamsSection.setVisible(false);
            membersSection.setVisible(true);
        });

        tabs.getChildren().addAll(teamsTab, membersTab);
        content.getChildren().addAll(tabs, teamsSection, membersSection);

        return content;
    }

    private VBox createTeamsSection() {
        VBox section = new VBox(10);

        Label title = new Label("Teams in Organisation");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        boolean isCurrentUserOrgLeader = OrganisationDatabase.isUserLeaderOfOrganisation(Session.getUser(), orgId);

        VBox createTeamBox = new VBox(10);
        createTeamBox.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-padding: 10;");

        Label createLabel = new Label("Create Team");
        createLabel.setStyle("-fx-font-weight: bold;");

        if (!isCurrentUserOrgLeader) {
            Label noPermLabel = new Label("Only organisation leaders can create teams");
            noPermLabel.setStyle("-fx-text-fill: #999; -fx-font-style: italic;");
            createTeamBox.getChildren().addAll(createLabel, noPermLabel);
        } else {
            HBox inputBox = new HBox(10);
            TextField teamNameInput = new TextField();
            teamNameInput.setPromptText("Team name");
            teamNameInput.setPrefWidth(300);

            Button createBtn = new Button("Create");
            createBtn.setStyle("-fx-padding: 5 15;");

            Label resultLabel = new Label();

            createBtn.setOnAction(e -> {
                String name = teamNameInput.getText().trim();

                if (name.isEmpty()) {
                    resultLabel.setText("\u2717 Team name cannot be empty");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                TeamDatabase.createTeamInOrganisation(name, orgId);
                teamNameInput.clear();

                resultLabel.setText("\u2713 Team created");
                resultLabel.setStyle("-fx-text-fill: green;");

                try {
                    Thread.sleep(500);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }

                loadTeams(section);
            });

            inputBox.getChildren().addAll(teamNameInput, createBtn);
            createTeamBox.getChildren().addAll(createLabel, inputBox, resultLabel);
        }

        VBox teamsList = new VBox(5);
        teamsList.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-width: 1;");

        loadTeams(teamsList);

        section.getChildren().addAll(title, createTeamBox, teamsList);

        return section;
    }

    private void loadTeams(VBox teamsList) {
        teamsList.getChildren().clear();

        for (Team t : TeamDatabase.getTeamsByOrganisation(orgId)) {
            HBox teamRow = new HBox(15);
            teamRow.setStyle("-fx-padding: 10; -fx-border-color: #eeeeee; -fx-border-width: 0 0 1 0;");
            teamRow.setAlignment(Pos.CENTER_LEFT);

            Label nameLabel = new Label(t.name);
            nameLabel.setStyle("-fx-font-size: 13; -fx-min-width: 250;");

            Button tasksBtn = new Button("Tasks");
            tasksBtn.setStyle("-fx-padding: 5 15;");
            tasksBtn.setOnAction(e -> {
                SceneManager.showTeamTasks(stage, t.id);
            });

            Button membersBtn = new Button("Members");
            membersBtn.setStyle("-fx-padding: 5 15;");
            membersBtn.setOnAction(e -> {
                showTeamMembersDialog(t.id);
            });

            HBox spacer = new HBox();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            teamRow.getChildren().addAll(nameLabel, spacer, tasksBtn, membersBtn);
            teamsList.getChildren().add(teamRow);
        }
    }

    private void loadMembers(VBox membersList) {
        membersList.getChildren().clear();

        boolean isCurrentUserOrgLeader = OrganisationDatabase.isUserLeaderOfOrganisation(Session.getUser(), orgId);
        int currentUserId = Session.getUser();

        List<Member> members = OrganisationDatabase.getOrganisationMembers(orgId);

        if (members.isEmpty()) {
            Label emptyLabel = new Label("No members");
            emptyLabel.setStyle("-fx-text-fill: #999;");
            membersList.getChildren().add(emptyLabel);
            return;
        }

        for (Member m : members) {
            HBox memberRow = new HBox(15);
            memberRow.setStyle("-fx-padding: 8; -fx-border-color: #eeeeee; -fx-border-width: 0 0 1 0;");
            memberRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            String prefix = m.role.equals("Organisation leader") ? "\u2b50 " : "";
            Label nameLabel = new Label(prefix + m.name);
            nameLabel.setStyle("-fx-font-size: 13; -fx-min-width: 200;");

            Label roleLabel = new Label("[" + m.role + "]");
            roleLabel.setStyle("-fx-text-fill: #0066cc; -fx-min-width: 150;");

            Button promoteBtn = new Button(m.role.equals("Organisation leader") ? "\u2193 Demote" : "\u2191 Promote");
            promoteBtn.setStyle("-fx-padding: 5 10; -fx-font-size: 11;");
            promoteBtn.setVisible(isCurrentUserOrgLeader);
            promoteBtn.setManaged(isCurrentUserOrgLeader);

            promoteBtn.setOnAction(e -> {
                if (m.role.equals("Organisation leader")) {
                    int leaderCount = (int) OrganisationDatabase.getOrganisationMembers(orgId).stream()
                            .filter(member -> member.role.equals("Organisation leader"))
                            .count();

                    if (leaderCount <= 1) {
                        showError("Cannot demote the last organisation leader");
                        return;
                    }

                    OrganisationDatabase.updateMemberRole(m.id, orgId, 1);
                } else {
                    //Demote current leader to member
                    OrganisationDatabase.updateMemberRole(m.id, orgId, 3); // Promote to leader
                    List<Member> allMembers = OrganisationDatabase.getOrganisationMembers(orgId);
                    for (Member leader : allMembers) {
                        if (leader.role.equals("Organisation leader") && !leader.name.equals(m.name) && leader.id != m.id) {
                            OrganisationDatabase.updateMemberRole(leader.id, orgId, 1); // Demote old leader
                        }
                    }
                }

                loadMembers(membersList);
            });

            Button removeBtn = new Button("\u2717 Remove");
            removeBtn.setStyle("-fx-padding: 5 10; -fx-font-size: 11; -fx-text-fill: white; -fx-background-color: #ff4444;");
            removeBtn.setVisible(isCurrentUserOrgLeader && m.id != currentUserId);
            removeBtn.setManaged(isCurrentUserOrgLeader && m.id != currentUserId);

            removeBtn.setOnAction(e -> {
                javafx.scene.control.Alert confirm = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Remove Member");
                confirm.setHeaderText("Remove from organisation?");
                confirm.setContentText("They will be removed from the organisation and all its teams.");

                confirm.showAndWait().ifPresent(response -> {
                    if (response == javafx.scene.control.ButtonType.OK) {
                        OrganisationDatabase.removeMember(m.id, orgId);
                        loadMembers(membersList);
                    }
                });
            });

            HBox spacer = new HBox();
            javafx.scene.layout.HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

            memberRow.getChildren().addAll(nameLabel, roleLabel, spacer, promoteBtn, removeBtn);
            membersList.getChildren().add(memberRow);
        }

        //Add/delete button for leaders
        if (isCurrentUserOrgLeader) {
            HBox deleteBox = new HBox(10);
            deleteBox.setStyle("-fx-padding: 10; -fx-border-color: #ff9999; -fx-border-width: 1;");

            Button deleteOrgBtn = new Button("\u2717 Delete Organisation");
            deleteOrgBtn.setStyle("-fx-padding: 8 15; -fx-text-fill: white; -fx-background-color: #ff0000;");

            deleteOrgBtn.setOnAction(e -> {
                javafx.scene.control.Alert confirm = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Delete Organisation");
                confirm.setHeaderText("Delete this organisation?");
                confirm.setContentText("This will delete the organisation and all its teams. This cannot be undone.");

                confirm.showAndWait().ifPresent(response -> {
                    if (response == javafx.scene.control.ButtonType.OK) {
                        OrganisationDatabase.deleteOrganisation(orgId);
                        SceneManager.showDashboard((javafx.stage.Stage) deleteOrgBtn.getScene().getWindow());
                    }
                });
            });

            deleteBox.getChildren().add(deleteOrgBtn);
            membersList.getChildren().add(deleteBox);
        }
    }

    private VBox createMembersSection() {
        VBox section = new VBox(10);

        Label title = new Label("Organisation Members");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        boolean isCurrentUserOrgLeader = OrganisationDatabase.isUserLeaderOfOrganisation(Session.getUser(), orgId);

        // Invite section
        VBox inviteBox = new VBox(10);
        inviteBox.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-padding: 10;");

        Label inviteLabel = new Label("Invite Member");
        inviteLabel.setStyle("-fx-font-weight: bold;");

        if (!isCurrentUserOrgLeader) {
            Label noPermLabel = new Label("Only organisation leaders can invite members");
            noPermLabel.setStyle("-fx-text-fill: #999; -fx-font-style: italic;");
            inviteBox.getChildren().addAll(inviteLabel, noPermLabel);
        } else {
            HBox inputBox = new HBox(10);
            TextField usernameInput = new TextField();
            usernameInput.setPromptText("Username");
            usernameInput.setPrefWidth(300);

            Button inviteBtn = new Button("Invite");
            inviteBtn.setStyle("-fx-padding: 5 15;");

            Label resultLabel = new Label();

            inviteBtn.setOnAction(e -> {
                String username = usernameInput.getText().trim();

                if (username.isEmpty()) {
                    resultLabel.setText("\u2717 Username cannot be empty");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                int userId = UserDatabase.getUserIdByName(username);

                if (userId == -1) {
                    resultLabel.setText("\u2717 User not found");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                OrganisationDatabase.sendOrganisationInvite(userId, orgId);
                usernameInput.clear();

                resultLabel.setText("\u2713 Invitation sent");
                resultLabel.setStyle("-fx-text-fill: green;");
            });

            inputBox.getChildren().addAll(usernameInput, inviteBtn);
            inviteBox.getChildren().addAll(inviteLabel, inputBox, resultLabel);
        }

        VBox membersList = new VBox(5);
        membersList.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-width: 1;");

        loadMembers(membersList);

        section.getChildren().addAll(title, inviteBox, membersList);

        return section;
    }

    private void showError(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showTeamMembersDialog(int teamId) {
        javafx.stage.Stage dialog = new javafx.stage.Stage();
        dialog.setTitle("Team Members");
        dialog.setWidth(600);
        dialog.setHeight(500);

        VBox content = (VBox) new TeamMembersView(teamId, orgId).getView();
        javafx.scene.Scene scene = new javafx.scene.Scene(content);
        dialog.setScene(scene);
        dialog.show();
    }

    public Scene getScene() {
        return new Scene(root, 1200, 700);
    }
}