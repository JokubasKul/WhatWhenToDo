package lt.viko.eif.jkulbokas.View;

import lt.viko.eif.jkulbokas.Database_files.OptionDatabase;
import lt.viko.eif.jkulbokas.Database_files.SubtaskDatabase;
import lt.viko.eif.jkulbokas.Models.Option;
import lt.viko.eif.jkulbokas.Models.Subtask;
import lt.viko.eif.jkulbokas.Models.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class SubtaskView {

    private VBox root = new VBox(10);
    private VBox listBox = new VBox(5);
    private Stage stage;
    private Task parentTask;

    public SubtaskView(Stage stage, Task task) {
        this.stage = stage;
        this.parentTask = task;

        root.setStyle("-fx-padding: 10;");

        Label title = new Label("Subtasks: " + task.name);
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        HBox inputBox = new HBox(10);
        TextField input = new TextField();
        input.setPromptText("New subtask");
        input.setPrefWidth(300);

        Button add = new Button("Add");
        add.setStyle("-fx-padding: 5 15;");

        add.setOnAction(e -> {
            if (!input.getText().trim().isEmpty()) {
                SubtaskDatabase.insertSubtask(task.id, input.getText());
                input.clear();
                loadSubtasks();
            }
        });

        inputBox.getChildren().addAll(input, add);

        ScrollPane scrollPane = new ScrollPane(listBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        listBox.setSpacing(5);
        listBox.setStyle("-fx-padding: 5;");

        Button back = new Button("\u2190 Back"); // ←
        back.setStyle("-fx-padding: 5 15;");
        back.setOnAction(e -> SceneManager.showDashboard(stage));

        root.getChildren().addAll(title, inputBox, scrollPane, back);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        loadSubtasks();
    }

    private void loadSubtasks() {
        listBox.getChildren().clear();

        for (Subtask sub : SubtaskDatabase.getSubtasks(parentTask.id)) {
            listBox.getChildren().add(createSubtaskCard(sub));
        }
    }

    private VBox createSubtaskCard(Subtask subtask) {
        VBox card = new VBox(0);
        card.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-background-color: #f9f9f9;");

        //Colour strip
        Pane strip = new Pane();
        strip.setPrefHeight(6);
        String colour = subtask.taskColour != null ? subtask.taskColour : "#D3D3D3";
        strip.setStyle("-fx-background-color: " + colour);

        strip.setOnMouseClicked(e -> {
            List<Option> colors = OptionDatabase.getColours();
            ChoiceDialog<Option> dialog = new ChoiceDialog<>(colors.get(0), colors);
            dialog.setTitle("Select Color");
            dialog.showAndWait().ifPresent(choice -> {
                SubtaskDatabase.updateSubtaskColour(subtask.id, choice.id);
                subtask.taskColour = OptionDatabase.getColourHex(choice.id);
                strip.setStyle("-fx-background-color: " + subtask.taskColour);
            });
            e.consume();
        });

        HBox row = new HBox(10);
        row.setStyle("-fx-padding: 8;");

        //Completion
        Label done = new Label("\u25cb"); // ○
        done.setStyle("-fx-font-size: 14; -fx-cursor: hand;");
        updateSubtaskCompletion(done, subtask);

        done.setOnMouseClicked(e -> {
            SubtaskDatabase.toggleSubtaskCompletion(subtask.id, subtask.isCompleted);
            subtask.isCompleted = (subtask.isCompleted == 1 ? 0 : 1);
            updateSubtaskCompletion(done, subtask);
            e.consume();
        });

        //Name
        Label name = new Label(subtask.name);
        name.setStyle("-fx-font-size: 12; -fx-cursor: hand;");
        name.setWrapText(true);

        TextField edit = new TextField(subtask.name);
        edit.setVisible(false);
        edit.setManaged(false);

        name.setOnMouseClicked(e -> {
            name.setVisible(false);
            name.setManaged(false);
            edit.setVisible(true);
            edit.setManaged(true);
            edit.requestFocus();
            edit.selectAll();
            e.consume();
        });

        edit.setOnAction(e -> {
            String newName = edit.getText().trim();
            if (!newName.isEmpty()) {
                SubtaskDatabase.updateSubtask(subtask.id, newName);
                subtask.name = newName;
                name.setText(newName);
            }
            edit.setVisible(false);
            edit.setManaged(false);
            name.setVisible(true);
            name.setManaged(true);
        });

        edit.focusedProperty().addListener((obs, o, n) -> {
            if (!n) {
                edit.setVisible(false);
                edit.setManaged(false);
                name.setVisible(true);
                name.setManaged(true);
            }
        });

        HBox nameBox = new HBox(10);
        nameBox.setHgrow(name, Priority.ALWAYS);
        nameBox.setHgrow(edit, Priority.ALWAYS);
        nameBox.getChildren().addAll(name, edit);

        Button delete = new Button("\u2717"); // ✗
        delete.setStyle("-fx-padding: 3 8; -fx-text-fill: red;");
        delete.setOnAction(e -> {
            SubtaskDatabase.deleteSubtask(subtask.id);
            loadSubtasks();
            e.consume();
        });

        row.getChildren().addAll(done, nameBox, delete);

        card.getChildren().addAll(strip, row);
        return card;
    }

    private void updateSubtaskCompletion(Label done, Subtask subtask) {
        if (subtask.isCompleted == 1) {
            done.setText("\u25cf");
            done.setStyle("-fx-font-size: 14; -fx-cursor: hand; -fx-text-fill: green;");
        } else {
            done.setText("\u25cb");
            done.setStyle("-fx-font-size: 14; -fx-cursor: hand; -fx-text-fill: black;");
        }
    }

    public Scene getScene() {
        return new Scene(root, 700, 600);
    }
}