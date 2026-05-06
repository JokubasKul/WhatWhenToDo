package lt.viko.eif.jkulbokas.View;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import lt.viko.eif.jkulbokas.Models.Task;
import javafx.stage.Stage;


public class SceneManager {

    public static void showLogin(Stage stage) {
        stage.setScene(new LoginView(stage).getScene());
        stage.show();
    }

    public static void showSignup(Stage stage) {
        stage.setScene(new SignupView(stage).getScene());
    }

    public static void showDashboard(Stage stage) {
        stage.setScene(new DashboardView(stage).getScene());
    }

    public static void showSubtasks(Stage stage, Task task) {
        stage.setScene(new SubtaskView(stage, task).getScene());
    }

    public static void showTeamTasks(Stage stage, int teamId) {
        TaskView taskView = new TaskView(stage, teamId, false);

        BorderPane layout = BaseView.createBaseLayout(stage, taskView.getView(), "Team Tasks");

        stage.setScene(new Scene(layout, 1200, 700));
    }

    public static void showInvitations(Stage stage) {
        stage.setScene(new InvitationsView(stage).getScene());
    }
}