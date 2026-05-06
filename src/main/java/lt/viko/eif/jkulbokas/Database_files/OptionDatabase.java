package lt.viko.eif.jkulbokas.Database_files;

import lt.viko.eif.jkulbokas.Models.Option;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OptionDatabase {

    //Get all available colours
    public static List<Option> getColours() {
        List<Option> list = new ArrayList<>();
        String sql = "SELECT colour_id, colour FROM colours";

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Option(
                        rs.getInt("colour_id"),
                        rs.getString("colour")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static String getColourHex(int id) {
        String sql = "SELECT hex FROM colours WHERE colour_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("hex");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "#D3D3D3";
    }
    //Gets all available priority's
    public static List<Option> getPriorities() {
        List<Option> list = new ArrayList<>();
        String sql = "SELECT priority_id, priority FROM task_priority";

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Option(
                        rs.getInt("priority_id"),
                        rs.getString("priority")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //Gets all available statuses
    public static List<Option> getStatuses() {
        List<Option> list = new ArrayList<>();
        String sql = "SELECT status_id, status FROM task_status";

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Option(
                        rs.getInt("status_id"),
                        rs.getString("status")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
