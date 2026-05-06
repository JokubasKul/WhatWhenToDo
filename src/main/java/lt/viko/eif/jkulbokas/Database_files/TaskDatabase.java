package lt.viko.eif.jkulbokas.Database_files;

import lt.viko.eif.jkulbokas.Models.Task;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDatabase {

    public static void insertTask(String taskName, int teamId) {
        String sql = "INSERT INTO tasks(team_id, task, isCompleted) VALUES(?, ?, 0)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, teamId);
            pstmt.setString(2, taskName);
            pstmt.executeUpdate();

        } catch (Exception e) {
            System.err.println("Error inserting task: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //Gets team's tasks
    public static List<Task> getTasksByTeam(int teamId) {
        List<Task> list = new ArrayList<>();

        String sql = """
            SELECT t.task_id,
                   t.task,
                   t.isCompleted,
                   p.priority,
                   s.status,
                   cp.hex AS priorityColour,
                   cs.hex AS statusColour,
                   u.user_name AS assignedUser,
                   c.comment,
                   col.hex AS taskColour
            FROM tasks t
            LEFT JOIN task_priority p ON t.priority_id = p.priority_id
            LEFT JOIN task_status s ON t.status_id = s.status_id
            LEFT JOIN colours cp ON p.colour_id = cp.colour_id
            LEFT JOIN colours cs ON s.colour_id = cs.colour_id
            LEFT JOIN colours col ON t.colour_id = col.colour_id
            LEFT JOIN assigned_tasks a ON t.task_id = a.task_id
            LEFT JOIN user u ON a.user_id = u.user_id
            LEFT JOIN task_comments c ON t.task_id = c.task_id
            WHERE t.team_id = ?
            ORDER BY t.isCompleted ASC, t.task_id DESC
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, teamId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Task(
                        rs.getInt("task_id"),
                        rs.getString("task"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getString("priorityColour"),
                        rs.getString("statusColour"),
                        rs.getString("assignedUser"),
                        rs.getInt("isCompleted"),
                        rs.getString("comment"),
                        rs.getString("taskColour")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //Renames task
    public static void updateTask(int taskId, String newName) {
        String sql = "UPDATE tasks SET task = ? WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newName);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void toggleTaskCompletion(int taskId, int currentState) {
        String sql = "UPDATE tasks SET isCompleted = ? WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentState == 1 ? 0 : 1);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateTaskColour(int taskId, int colourId) {
        String sql = "UPDATE tasks SET colour_id = ? WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, colourId);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateTaskPriority(int taskId, int priorityId) {
        String sql = "UPDATE tasks SET priority_id = ? WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, priorityId);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateTaskStatus(int taskId, int statusId) {
        String sql = "UPDATE tasks SET status_id = ? WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, statusId);
            pstmt.setInt(2, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Add/edit comment
    public static void upsertTaskComment(int taskId, String comment) {
        String sql = """
            INSERT INTO task_comments(task_id, comment)
            VALUES(?, ?)
            ON CONFLICT(task_id)
            DO UPDATE SET comment = excluded.comment
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setString(2, comment);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Delete comment
    public static void deleteTaskComment(int taskId) {
        String sql = "DELETE FROM task_comments WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}