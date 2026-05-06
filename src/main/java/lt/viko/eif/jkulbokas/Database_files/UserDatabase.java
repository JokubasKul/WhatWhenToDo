package lt.viko.eif.jkulbokas.Database_files;

import java.sql.*;

public class UserDatabase {

    //Finds user_id from email and password
    public static int login(String email, String password) {
        String sql = "SELECT user_id FROM user_login WHERE email = ? AND password = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public static boolean signup(String name, String email, String password) {
        String insertUser = "INSERT INTO user(user_name) VALUES(?)";
        String insertLogin = "INSERT INTO user_login(user_id, email, password) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            //Creates the user
            PreparedStatement userStmt = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, name);
            userStmt.executeUpdate();

            ResultSet rsUser = userStmt.getGeneratedKeys();
            rsUser.next();
            int userId = rsUser.getInt(1);

            //Adds data to user_login
            PreparedStatement loginStmt = conn.prepareStatement(insertLogin);
            loginStmt.setInt(1, userId);
            loginStmt.setString(2, email);
            loginStmt.setString(3, password);
            loginStmt.executeUpdate();

            conn.commit();

            //Creates personal team
            TeamDatabase.createPersonalTeam(userId, name + "'s tasks");

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    //Gets user id by name
    public static int getUserIdByName(String name) {
        String sql = "SELECT user_id FROM user WHERE user_name = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }
}
