package lt.viko.eif.jkulbokas.View;

import javafx.scene.Parent;
import lt.viko.eif.jkulbokas.Database_files.InvitationDatabase;
import lt.viko.eif.jkulbokas.Database_files.TeamDatabase;
import lt.viko.eif.jkulbokas.Database_files.UserDatabase;
import lt.viko.eif.jkulbokas.Database_files.OrganisationDatabase;
import lt.viko.eif.jkulbokas.Models.Member;
import lt.viko.eif.jkulbokas.Models.Session;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.util.List;


public class TeamMembersView {

    private VBox root = new VBox(10);
    private int teamId;
    private Integer organisationId; // null if standalone team


    public TeamMembersView(int teamId, Integer organisationId) {
        this.teamId = teamId;
        this.organisationId = organisationId;
        root.setStyle("-fx-padding: 10;");

        Label title = new Label("Team Members");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        VBox inviteSection = createInviteSection();

        root.getChildren().addAll(title, inviteSection);

        loadMembers();
    }

    private VBox createInviteSection() {
        VBox section = new VBox(10);
        section.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-padding: 10; -fx-border-radius: 5;");

        Label inviteLabel = new Label("Invite User");
        inviteLabel.setStyle("-fx-font-weight: bold;");

        //Checks if current user is team leader
        boolean isCurrentUserTeamLeader = TeamDatabase.isUserLeaderOfTeam(Session.getUser(), teamId);

        //Checks if user is organisation leader
        boolean isCurrentUserOrgLeader = (organisationId != null) ?
                OrganisationDatabase.isUserLeaderOfOrganisation(Session.getUser(), organisationId) : false;

        boolean canInvite = isCurrentUserTeamLeader || isCurrentUserOrgLeader;

        HBox inputBox = new HBox(10);

        if (!canInvite) {//Aren't leaders
            Label noPermLabel = new Label("Only team or organisation leaders can invite members");
            noPermLabel.setStyle("-fx-text-fill: #999; -fx-font-style: italic;");
            section.getChildren().addAll(inviteLabel, noPermLabel);
        } else if (organisationId != null) {
            ComboBox<Member> memberCombo = new ComboBox<>();
            memberCombo.setPrefWidth(250);

            List<Member> orgMembers = OrganisationDatabase.getOrganisationMembers(organisationId);

            //Filters out members who already belong to the team
            List<Member> teamMembers = TeamDatabase.getTeamMembers(teamId);
            List<Integer> teamMemberIds = teamMembers.stream()
                    .map(m -> Integer.parseInt(m.id + ""))
                    .toList();

            orgMembers.removeIf(m -> teamMemberIds.contains(m.id));

            memberCombo.getItems().addAll(orgMembers);

            // Custom cell to display member name
            memberCombo.setCellFactory(param -> new ListCell<Member>() {
                @Override
                protected void updateItem(Member item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? "" : item.name + " [" + item.role + "]");
                }
            });

            memberCombo.setButtonCell(new ListCell<Member>() {
                @Override
                protected void updateItem(Member item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? "Select member" : item.name);
                }
            });

            Button inviteBtn = new Button("Send Invite");
            inviteBtn.setStyle("-fx-padding: 5 15;");

            Label resultLabel = new Label();
            resultLabel.setStyle("-fx-text-fill: #666;");

            inviteBtn.setOnAction(e -> {
                Member selected = memberCombo.getValue();

                if (selected == null) {
                    resultLabel.setText("\u2717 Please select a member");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                //Sends invite
                int userId = UserDatabase.getUserIdByName(selected.name);
                if (userId == -1) {
                    resultLabel.setText("\u2717 Error: User not found");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                InvitationDatabase.sendTeamInvite(userId, teamId);
                memberCombo.setValue(null);

                resultLabel.setText("\u2713 Invitation sent to " + selected.name);
                resultLabel.setStyle("-fx-text-fill: green;");
            });

            inputBox.getChildren().addAll(memberCombo, inviteBtn);
            section.getChildren().addAll(inviteLabel, inputBox, resultLabel);

        } else {
            TextField usernameInput = new TextField();
            usernameInput.setPromptText("Username to invite");
            usernameInput.setPrefWidth(250);

            Button inviteBtn = new Button("Send Invite");
            inviteBtn.setStyle("-fx-padding: 5 15;");

            Label resultLabel = new Label();
            resultLabel.setStyle("-fx-text-fill: #666;");

            inviteBtn.setOnAction(e -> {
                String username = usernameInput.getText().trim();

                if (username.isEmpty()) {
                    resultLabel.setText("\u2717 Username cannot be empty");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                int userId = UserDatabase.getUserIdByName(username);

                if (userId == -1) {
                    resultLabel.setText("\u2717 User not found: " + username);
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                InvitationDatabase.sendTeamInvite(userId, teamId);
                usernameInput.clear();

                resultLabel.setText("\u2713 Invitation sent to " + username);
                resultLabel.setStyle("-fx-text-fill: green;");
            });

            inputBox.getChildren().addAll(usernameInput, inviteBtn);
            section.getChildren().addAll(inviteLabel, inputBox, resultLabel);
        }

        return section;
    }

    //Loads team members
    private void loadMembers() {
        root.getChildren().removeIf(node -> node instanceof HBox);

        Label membersLabel = new Label("Members");
        membersLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
        root.getChildren().add(membersLabel);

        boolean isCurrentUserTeamLeader = TeamDatabase.isUserLeaderOfTeam(Session.getUser(), teamId);

        for (Member m : TeamDatabase.getTeamMembers(teamId)) {
            root.getChildren().add(createMemberRow(m, isCurrentUserTeamLeader));
        }
    }


    private HBox createMemberRow(Member m, boolean isCurrentUserLeader) {
        HBox row = new HBox(15);
        row.setStyle("-fx-padding: 8; -fx-border-color: #eeeeee; -fx-border-width: 0 0 1 0;");
        row.setAlignment(Pos.CENTER_LEFT);

        String prefix = m.role.equals("Team leader") ? "\u2b50 " : "";
        Label nameLabel = new Label(prefix + m.name);
        nameLabel.setStyle("-fx-font-size: 13; -fx-min-width: 150;");

        Label roleLabel = new Label("[" + m.role + "]");
        roleLabel.setStyle("-fx-text-fill: #0066cc; -fx-min-width: 150;");

        // Promote button - only visible to team leaders
        Button promoteBtn = new Button(m.role.equals("Team leader") ? "\u2193 Demote" : "\u2191 Promote");
        promoteBtn.setStyle("-fx-padding: 5 10; -fx-font-size: 11;");
        promoteBtn.setVisible(isCurrentUserLeader);
        promoteBtn.setManaged(isCurrentUserLeader);

        promoteBtn.setOnAction(e -> {
            //Check if trying to demote the only leader
            if (m.role.equals("Team leader")) {
                int leaderCount = (int) TeamDatabase.getTeamMembers(teamId).stream()
                        .filter(member -> member.role.equals("Team leader"))
                        .count();

                if (leaderCount <= 1) {
                    showError("Cannot demote yourself, you have to promote someone");
                    return;
                }
            }

            //If promoting a member to leader, demote current leader to member
            if (!m.role.equals("Team leader")) {
                List<Member> allMembers = TeamDatabase.getTeamMembers(teamId);
                for (Member leader : allMembers) {
                    if (leader.role.equals("Team leader")) {
                        TeamDatabase.updateMemberRole(leader.id, teamId, 1); // Demote old leader to member
                        break;
                    }
                }
            }

            int newRole = m.role.equals("Team leader") ? 1 : 2;
            TeamDatabase.updateMemberRole(m.id, teamId, newRole);
            loadMembers();
        });

        //Remove button - only visible to team leaders
        Button removeBtn = new Button("\u2717 Remove");
        removeBtn.setStyle("-fx-padding: 5 10; -fx-font-size: 11; -fx-text-fill: white; -fx-background-color: #ff4444;");
        removeBtn.setVisible(isCurrentUserLeader);
        removeBtn.setManaged(isCurrentUserLeader);

        removeBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Remove Member");
            confirm.setHeaderText("Remove " + m.name + "?");
            confirm.setContentText("They will be removed from the team.");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    TeamDatabase.removeMember(m.id, teamId);
                    loadMembers();
                }
            });
        });

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(nameLabel, roleLabel, spacer, promoteBtn, removeBtn);

        return row;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Parent getView() {
        return root;
    }
}