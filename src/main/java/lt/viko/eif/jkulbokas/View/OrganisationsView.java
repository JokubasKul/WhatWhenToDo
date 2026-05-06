package lt.viko.eif.jkulbokas.View;

import javafx.scene.Parent;
import lt.viko.eif.jkulbokas.Database_files.OrganisationDatabase;
import lt.viko.eif.jkulbokas.Models.Organisation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


public class OrganisationsView {

    private VBox root = new VBox(10);
    private VBox organisationsList = new VBox(5);
    private Stage stage;

    public OrganisationsView(Stage stage) {
        this.stage = stage;
        root.setStyle("-fx-padding: 10;");

        Label title = new Label("Organisations");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        VBox createSection = createOrganisationSection();

        organisationsList.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-width: 1;");

        root.getChildren().addAll(title, createSection, organisationsList);

        load();
    }

    private VBox createOrganisationSection() {
        VBox section = new VBox(10);
        section.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-padding: 10; -fx-border-radius: 5;");

        Label createLabel = new Label("Create Organisation");
        createLabel.setStyle("-fx-font-weight: bold;");

        HBox inputBox = new HBox(10);

        TextField nameInput = new TextField();
        nameInput.setPromptText("Organisation name");
        nameInput.setPrefWidth(300);

        Button createBtn = new Button("Create");
        createBtn.setStyle("-fx-padding: 5 20;");

        Label resultLabel = new Label();

        createBtn.setOnAction(e -> {
            String name = nameInput.getText().trim();

            if (name.isEmpty()) {
                resultLabel.setText("\u2717 Name cannot be empty");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            OrganisationDatabase.createOrganisation(name);
            nameInput.clear();

            resultLabel.setText("\u2713 Organisation created");
            resultLabel.setStyle("-fx-text-fill: green;");

            try {
                Thread.sleep(500);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }

            load();
        });

        inputBox.getChildren().addAll(nameInput, createBtn);
        section.getChildren().addAll(createLabel, inputBox, resultLabel);

        return section;
    }

    private void load() {
        organisationsList.getChildren().clear();

        for (Organisation org : OrganisationDatabase.getUserOrganisations()) {
            organisationsList.getChildren().add(createOrganisationRow(org));
        }
    }

    private HBox createOrganisationRow(Organisation org) {
        HBox row = new HBox(15);
        row.setStyle("-fx-padding: 10; -fx-border-color: #eeeeee; -fx-border-width: 0 0 1 0;");
        row.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(org.name);
        nameLabel.setStyle("-fx-font-size: 14; -fx-min-width: 200;");

        Label ownerLabel = new Label("Owner: " + org.owner);
        ownerLabel.setStyle("-fx-text-fill: #666; -fx-min-width: 200;");

        Button viewBtn = new Button("View & Manage");
        viewBtn.setStyle("-fx-padding: 5 15;");

        viewBtn.setOnAction(e -> {
            javafx.scene.Scene scene = new OrganisationDetailView(stage, org.id).getScene();
            stage.setScene(scene);
        });

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(nameLabel, ownerLabel, spacer, viewBtn);

        return row;
    }

    public Parent getView() {
        return root;
    }
}