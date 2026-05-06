package lt.viko.eif.jkulbokas.View;

import javafx.scene.layout.*;
import lt.viko.eif.jkulbokas.Database_files.OptionDatabase;
import lt.viko.eif.jkulbokas.Database_files.TaskDatabase;
import lt.viko.eif.jkulbokas.Database_files.TeamDatabase;
import lt.viko.eif.jkulbokas.Models.Option;
import lt.viko.eif.jkulbokas.Models.Session;
import lt.viko.eif.jkulbokas.Models.Task;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.List;

public class TaskView {

    public static void makeTooltipInstant(Tooltip tooltip) {
        tooltip.setShowDelay(Duration.ZERO);
        tooltip.setShowDuration(Duration.seconds(5));
        tooltip.setHideDelay(Duration.ZERO);
    }

    private Stage stage;
    private VBox root = new VBox(0);
    private VBox taskContainer = new VBox(10);
    private int teamId;

    private boolean isPersonalTeam;

    public TaskView(Stage stage, int teamId, boolean isPersonalTeam) {
        this.stage = stage;
        this.teamId = teamId;
        this.isPersonalTeam = isPersonalTeam;

        root.setStyle("-fx-padding: 0;");

        root.getChildren().add(createTaskHeader(teamId));

        VBox mainContent = new VBox(10);
        mainContent.setStyle("-fx-padding: 10;");

        Label title = new Label("Tasks");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        HBox inputBox = new HBox(10);
        boolean canAddTasks = isPersonalTeam || TeamDatabase.isUserMemberOfTeam(Session.getUser(), teamId);

        //Only show input if user is member or it's personal
        if (canAddTasks) {
            TextField input = new TextField();
            input.setPromptText("New task");
            input.setPrefWidth(300);

            Button addBtn = new Button("Add");
            addBtn.setStyle("-fx-padding: 5 15;");

            addBtn.setOnAction(e -> {
                if (!input.getText().trim().isEmpty()) {
                    TaskDatabase.insertTask(input.getText(), teamId);
                    input.clear();
                    loadTasks();
                }
            });

            inputBox.getChildren().addAll(input, addBtn);
        }

        ScrollPane scrollPane = new ScrollPane(taskContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        taskContainer.setSpacing(5);
        taskContainer.setStyle("-fx-padding: 5;");

        mainContent.getChildren().addAll(title);
        if (canAddTasks) {
            mainContent.getChildren().add(inputBox);
        }
        mainContent.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().add(mainContent);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        loadTasks();
    }

    private HBox createTaskHeader(int teamId) {
        HBox header = new HBox(15);
        header.setStyle("-fx-padding: 10; -fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 0 0 1 0;");
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(isPersonalTeam ? "Personal Tasks" : "Team Tasks");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        //Only show leave button if NOT personal team
        if (!isPersonalTeam) {
            Button leaveBtn = new Button("\u2190 Leave Team");
            leaveBtn.setStyle("-fx-padding: 5 15; -fx-font-size: 12;");
            leaveBtn.setOnAction(e -> {
                javafx.scene.control.Alert confirm = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Leave Team");
                confirm.setHeaderText("Are you sure?");
                confirm.setContentText("You will be removed from this team.");

                confirm.showAndWait().ifPresent(response -> {
                    if (response == javafx.scene.control.ButtonType.OK) {
                        TeamDatabase.leaveTeam(Session.getUser(), teamId);
                        SceneManager.showDashboard(stage);
                    }
                });
            });
            header.getChildren().addAll(title, spacer, leaveBtn);
        } else {
            header.getChildren().addAll(title, spacer);
        }

        return header;
    }

    private void loadTasks() {
        taskContainer.getChildren().clear();

        //Check if user has access to this team's tasks
        if (!isPersonalTeam && !TeamDatabase.isUserMemberOfTeam(Session.getUser(), teamId)) {
            Label errorLabel = new Label("\u2717 You don't have access to this team's tasks");
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14;");
            taskContainer.getChildren().add(errorLabel);
            return;
        }

        //Show tasks
        for (Task t : TaskDatabase.getTasksByTeam(teamId)) {
            VBox card = createTaskCard(t);
            taskContainer.getChildren().add(card);
        }
    }

    private VBox createTaskCard(Task task) {
        VBox card = new VBox(0);
        card.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-background-color: #f9f9f9;");

        //Colour strip at top
        Pane colorStrip = new Pane();
        colorStrip.setPrefHeight(8);
        String color = task.taskColour != null ? task.taskColour : "#D3D3D3";
        colorStrip.setStyle("-fx-background-color: " + color + ";");

        colorStrip.setOnMouseClicked(e -> {
            showColourDialog(task, colorStrip);
            e.consume();
        });

        //Main content
        HBox content = new HBox(10);
        content.setStyle("-fx-padding: 8;");

        //Completion toggle
        Label complete = new Label("\u25cb"); // ○
        complete.setStyle("-fx-font-size: 16; -fx-cursor: hand; -fx-text-fill: black;");
        updateCompletionUI(complete, task);

        complete.setOnMouseClicked(e -> {
            TaskDatabase.toggleTaskCompletion(task.id, task.isCompleted);
            task.isCompleted = (task.isCompleted == 1 ? 0 : 1);
            updateCompletionUI(complete, task);
            e.consume();
        });

        //Priority selector
        Label priority = new Label("P");
        priority.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 4 6; " +
                "-fx-border-color: #333; -fx-border-width: 1; -fx-cursor: hand; " +
                "-fx-background-color: " + (task.priorityColour != null ? task.priorityColour : "#D3D3D3") + ";");
        Tooltip priorityTip = new Tooltip(task.priority != null ? task.priority : "Click to set priority");
        makeTooltipInstant(priorityTip);
        priority.setTooltip(priorityTip);

        priority.setOnMouseClicked(e -> {
            showPriorityDialog(task, priority);
            e.consume();
        });

        //Status selector
        Label status = new Label("S");
        status.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 4 6; " +
                "-fx-border-color: #333; -fx-border-width: 1; -fx-cursor: hand; " +
                "-fx-background-color: " + (task.statusColour != null ? task.statusColour : "#D3D3D3") + ";");
        Tooltip statusTip = new Tooltip(task.status != null ? task.status : "Click to set status");
        makeTooltipInstant(statusTip);
        status.setTooltip(statusTip);

        status.setOnMouseClicked(e -> {
            showStatusDialog(task, status);
            e.consume();
        });

        //Task name (clickable for edit)
        Label nameLabel = new Label(task.name);
        nameLabel.setStyle("-fx-font-size: 13; -fx-cursor: hand;");
        nameLabel.setWrapText(true);

        TextField editField = new TextField(task.name);
        editField.setVisible(false);
        editField.setManaged(false);

        nameLabel.setOnMouseClicked(e -> {
            nameLabel.setVisible(false);
            nameLabel.setManaged(false);
            editField.setVisible(true);
            editField.setManaged(true);
            editField.requestFocus();
            editField.selectAll();
            e.consume();
        });

        editField.setOnAction(e -> {
            String newName = editField.getText().trim();
            if (!newName.isEmpty()) {
                TaskDatabase.updateTask(task.id, newName);
                task.name = newName;
                nameLabel.setText(newName);
            }
            switchToLabel(nameLabel, editField);
            e.consume();
        });

        editField.focusedProperty().addListener((obs, o, n) -> {
            if (!n) switchToLabel(nameLabel, editField);
        });

        HBox nameBox = new HBox(10);
        nameBox.setHgrow(nameLabel, Priority.ALWAYS);
        nameBox.setHgrow(editField, Priority.ALWAYS);
        nameBox.getChildren().addAll(nameLabel, editField);

        //Comment icon
        Label commentIcon = new Label("\ud83d\udcc4"); // 📄 or try other unicode
        commentIcon.setStyle("-fx-font-size: 13; -fx-cursor: hand; -fx-text-fill: gray;");
        if (task.comment != null && !task.comment.isEmpty()) {
            commentIcon.setStyle("-fx-font-size: 13; -fx-cursor: hand; -fx-text-fill: blue;");
            Tooltip commentTip = new Tooltip(task.comment);
            makeTooltipInstant(commentTip);
            commentIcon.setTooltip(commentTip);
        } else {
            Tooltip commentTip = new Tooltip("Click to add comment");
            makeTooltipInstant(commentTip);
            commentIcon.setTooltip(commentTip);
        }

        commentIcon.setOnMouseClicked(e -> {
            showCommentDialog(task, commentIcon);
            e.consume();
        });

        //Subtasks button
        Button subtasksBtn = new Button("\u25bc"); // ▼
        subtasksBtn.setStyle("-fx-padding: 3 8; -fx-font-size: 11;");
        subtasksBtn.setOnAction(e -> SceneManager.showSubtasks(stage, task));

        //Delete button
        Button deleteBtn = new Button("\u2717"); // ✗
        deleteBtn.setStyle("-fx-padding: 3 8; -fx-text-fill: red;");
        deleteBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Task");
            confirm.setHeaderText("Are you sure?");
            confirm.setContentText("This will delete the task and all its subtasks.");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    TaskDatabase.deleteTask(task.id);
                    loadTasks();
                }
            });
            e.consume();
        });

        content.getChildren().addAll(complete, priority, status, nameBox, commentIcon, subtasksBtn, deleteBtn);

        card.getChildren().addAll(colorStrip, content);
        return card;
    }

    private void showColourDialog(Task task, Pane colorStrip) {
        List<Option> colours = OptionDatabase.getColours();
        if (colours.isEmpty()) {
            System.err.println("No colors found");
            return;
        }

        ChoiceDialog<Option> dialog = new ChoiceDialog<>(colours.get(0), colours);
        dialog.setTitle("Select Color");
        dialog.setHeaderText("Choose task color");

        dialog.showAndWait().ifPresent(choice -> {
            if (choice != null) {
                TaskDatabase.updateTaskColour(task.id, choice.id);
                String newColour = OptionDatabase.getColourHex(choice.id);
                task.taskColour = newColour;
                colorStrip.setStyle("-fx-background-color: " + newColour + ";");
            }
        });
    }

    private void showPriorityDialog(Task task, Label priorityLabel) {
        List<Option> priorities = OptionDatabase.getPriorities();

        if (priorities.isEmpty()) {
            System.err.println("No priorities found");
            return;
        }

        ChoiceDialog<Option> dialog = new ChoiceDialog<>(priorities.get(0), priorities);
        dialog.setTitle("Select Priority");
        dialog.setHeaderText("Choose priority for: " + task.name);

        dialog.showAndWait().ifPresent(choice -> {
            if (choice != null) {
                TaskDatabase.updateTaskPriority(task.id, choice.id);
                loadTasks();
            }
        });
    }

    private void showStatusDialog(Task task, Label statusLabel) {
        List<Option> statuses = OptionDatabase.getStatuses();

        if (statuses.isEmpty()) {
            System.err.println("No statuses found");
            return;
        }

        ChoiceDialog<Option> dialog = new ChoiceDialog<>(statuses.get(0), statuses);
        dialog.setTitle("Select Status");
        dialog.setHeaderText("Choose status for: " + task.name);

        dialog.showAndWait().ifPresent(choice -> {
            if (choice != null) {
                TaskDatabase.updateTaskStatus(task.id, choice.id);
                loadTasks();
            }
        });
    }

    private void showCommentDialog(Task task, Label commentIcon) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit Comment");
        dialog.setHeaderText("Comment for: " + task.name);

        TextArea textArea = new TextArea();
        textArea.setText(task.comment != null ? task.comment : "");
        textArea.setWrapText(true);
        textArea.setPrefRowCount(4);
        textArea.setPrefColumnCount(40);

        dialog.getDialogPane().setContent(textArea);

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType deleteButton = new ButtonType("Delete", ButtonBar.ButtonData.LEFT);
        ButtonType cancelButton = ButtonType.CANCEL;

        dialog.getDialogPane().getButtonTypes().addAll(saveButton, deleteButton, cancelButton);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == saveButton) {
                return "SAVE:" + textArea.getText();
            } else if (buttonType == deleteButton) {
                return "DELETE";
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result != null && !result.isEmpty()) {
                if (result.equals("DELETE")) {
                    TaskDatabase.deleteTaskComment(task.id);
                    task.comment = null;
                } else if (result.startsWith("SAVE:")) {
                    String comment = result.substring(5);
                    if (!comment.trim().isEmpty()) {
                        TaskDatabase.upsertTaskComment(task.id, comment.trim());
                        task.comment = comment.trim();
                    } else {
                        TaskDatabase.deleteTaskComment(task.id);
                        task.comment = null;
                    }
                }
                loadTasks();
            }
        });
    }

    private void updateCompletionUI(Label complete, Task task) {
        if (task.isCompleted == 1) {
            complete.setText("\u25cf"); // ●
            complete.setStyle("-fx-font-size: 16; -fx-cursor: hand; -fx-text-fill: green;");
        } else {
            complete.setText("\u25cb"); // ○
            complete.setStyle("-fx-font-size: 16; -fx-cursor: hand; -fx-text-fill: black;");
        }
    }

    private void switchToLabel(Label nameLabel, TextField editField) {
        editField.setVisible(false);
        editField.setManaged(false);
        nameLabel.setVisible(true);
        nameLabel.setManaged(true);
    }

    public Scene getScene() {
        return new Scene(root, 900, 600);
    }

    public Parent getView() {
        return root;
    }
}