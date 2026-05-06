package lt.viko.eif.jkulbokas.Database_files;

import lt.viko.eif.jkulbokas.Models.Subtask;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all subtask-related database operations.
 * - Create/Read/Update/Delete subtasks
 * - Subtask colors and completion
 */
public class SubtaskDatabase {

    //Gets all subtasks of a task
    public static List<Subtask> getSubtasks(int taskId) {
        List<Subtask> list = new ArrayList<>();

        String sql = """
            SELECT st.subtask_id,
                   st.subtask,
                   st.isCompleted,
                   sp.priority,
                   ss.status,
                   csp.hex AS priorityColour,
                   css.hex AS statusColour,
                   sc.hex AS taskColour
            FROM subtasks st
            LEFT JOIN task_priority sp ON st.priority_id = sp.priority_id
            LEFT JOIN task_status ss ON st.status_id = ss.status_id
            LEFT JOIN colours csp ON sp.colour_id = csp.colour_id
            LEFT JOIN colours css ON ss.colour_id = css.colour_id
            LEFT JOIN colours sc ON st.colour_id = sc.colour_id
            WHERE st.task_id = ?
            ORDER BY st.isCompleted ASC, st.subtask_id DESC
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Subtask(
                        rs.getInt("subtask_id"),
                        rs.getString("subtask"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getString("priorityColour"),
                        rs.getString("statusColour"),
                        rs.getInt("isCompleted"),
                        rs.getString("taskColour")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void insertSubtask(int taskId, String name) {
        String sql = "INSERT INTO subtasks(task_id, subtask, isCompleted) VALUES(?, ?, 0)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setString(2, name);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Updates subtask
    public static void updateSubtask(int id, String name) {
        String sql = "UPDATE subtasks SET subtask = ? WHERE subtask_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteSubtask(int id) {
        String sql = "DELETE FROM subtasks WHERE subtask_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void toggleSubtaskCompletion(int id, int currentState) {
        String sql = "UPDATE subtasks SET isCompleted = ? WHERE subtask_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentState == 1 ? 0 : 1);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateSubtaskColour(int subtaskId, int colourId) {
        String sql = "UPDATE subtasks SET colour_id = ? WHERE subtask_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, colourId);
            pstmt.setInt(2, subtaskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateSubtaskPriority(int subtaskId, int priorityId) {
        String sql = "UPDATE subtasks SET priority_id = ? WHERE subtask_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, priorityId);
            pstmt.setInt(2, subtaskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateSubtaskStatus(int subtaskId, int statusId) {
        String sql = "UPDATE subtasks SET status_id = ? WHERE subtask_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, statusId);
            pstmt.setInt(2, subtaskId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
