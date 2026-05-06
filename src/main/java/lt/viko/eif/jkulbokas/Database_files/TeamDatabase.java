package lt.viko.eif.jkulbokas.Database_files;

import lt.viko.eif.jkulbokas.Models.Member;
import lt.viko.eif.jkulbokas.Models.Team;
import lt.viko.eif.jkulbokas.Models.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDatabase {

    //Gets users teams, except the personal ones
    public static List<Team> getUserTeams(int userId) {
        List<Team> list = new ArrayList<>();

        String sql = """
        SELECT t.team_id, t.name, m.role_id
        FROM teams t
        INNER JOIN members m ON t.team_id = m.team_id
        WHERE m.user_id = ?
        AND m.role_id != 4
        AND t.organisation_id IS NULL
        ORDER BY t.name ASC
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Team(
                        rs.getInt("team_id"),
                        rs.getString("name"),
                        rs.getInt("role_id")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //Gets personal teams
    public static Team getPersonalTeam(int userId) {
        String sql = """
        SELECT t.team_id, t.name, m.role_id
        FROM teams t
        INNER JOIN members m ON t.team_id = m.team_id
        WHERE m.user_id = ? 
        AND m.role_id = 4
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Team(
                        rs.getInt("team_id"),
                        rs.getString("name"),
                        rs.getInt("role_id")
                );
            }

        } catch (Exception e) {
            System.err.println("Error getting personal team for user " + userId);
            e.printStackTrace();
        }

        return null;
    }

    //Creates personal team
    public static void createPersonalTeam(int userId, String teamName) {
        String insertTeam = "INSERT INTO teams(name, owner_id) VALUES(?, ?)";
        String addMember = "INSERT INTO members(user_id, team_id, role_id) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            PreparedStatement teamStmt = conn.prepareStatement(insertTeam, Statement.RETURN_GENERATED_KEYS);
            teamStmt.setString(1, teamName);
            teamStmt.setInt(2, userId);
            teamStmt.executeUpdate();

            ResultSet rs = teamStmt.getGeneratedKeys();
            rs.next();
            int teamId = rs.getInt(1);

            PreparedStatement memberStmt = conn.prepareStatement(addMember);
            memberStmt.setInt(1, userId);
            memberStmt.setInt(2, teamId);
            memberStmt.setInt(3, 4); // role_id 4 = Personal tasks
            memberStmt.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Creates team
    public static void createTeam(String name) {
        int userId = Session.getUser();

        String insertTeam = "INSERT INTO teams(name, owner_id) VALUES(?, ?)";//Creates team
        String addMember = "INSERT INTO members(user_id, team_id, role_id) VALUES(?, ?, ?)";//Adds creator as leader

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            PreparedStatement teamStmt = conn.prepareStatement(insertTeam, Statement.RETURN_GENERATED_KEYS);
            teamStmt.setString(1, name);
            teamStmt.setInt(2, userId);
            teamStmt.executeUpdate();

            ResultSet rs = teamStmt.getGeneratedKeys();
            rs.next();
            int teamId = rs.getInt(1);

            PreparedStatement memberStmt = conn.prepareStatement(addMember);
            memberStmt.setInt(1, userId);
            memberStmt.setInt(2, teamId);
            memberStmt.setInt(3, 2); // leader
            memberStmt.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void createTeamInOrganisation(String name, int organisationId) {
        int userId = Session.getUser();

        String insertTeam = "INSERT INTO teams(name, organisation_id, owner_id) VALUES(?, ?, ?)";//Adds a team for the organisation
        String addMember = "INSERT INTO members(user_id, team_id, role_id) VALUES(?, ?, ?)";//Adds member as leader

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            PreparedStatement teamStmt = conn.prepareStatement(insertTeam, Statement.RETURN_GENERATED_KEYS);
            teamStmt.setString(1, name);
            teamStmt.setInt(2, organisationId);
            teamStmt.setInt(3, userId);
            teamStmt.executeUpdate();

            ResultSet rs = teamStmt.getGeneratedKeys();
            rs.next();
            int teamId = rs.getInt(1);

            PreparedStatement memberStmt = conn.prepareStatement(addMember);
            memberStmt.setInt(1, userId);
            memberStmt.setInt(2, teamId);
            memberStmt.setInt(3, 2); // leader
            memberStmt.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Gets that organisations teams
    public static List<Team> getTeamsByOrganisation(int organisationId) {
        List<Team> list = new ArrayList<>();

        String sql = """
        SELECT t.team_id, t.name, COALESCE(m.role_id, 0) as role_id
        FROM teams t
        LEFT JOIN members m ON t.team_id = m.team_id 
            AND m.user_id = ?
        WHERE t.organisation_id = ?
        ORDER BY t.name ASC
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Session.getUser());
            pstmt.setInt(2, organisationId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Team(
                        rs.getInt("team_id"),
                        rs.getString("name"),
                        rs.getInt("role_id")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //Gets the team members
    public static List<Member> getTeamMembers(int teamId) {
        List<Member> list = new ArrayList<>();

        String sql = """
            SELECT m.member_id, u.user_name, r.role
            FROM members m
            JOIN user u ON m.user_id = u.user_id
            JOIN roles r ON m.role_id = r.role_id
            WHERE m.team_id = ?
            ORDER BY u.user_name ASC
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, teamId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Member(
                        rs.getInt("member_id"),
                        rs.getString("user_name"),
                        rs.getString("role")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //Changes role
    public static void updateMemberRole(int memberId, int teamId, int roleId) {
        String sql = "UPDATE members SET role_id = ? WHERE member_id = ? AND team_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roleId);
            pstmt.setInt(2, memberId);
            pstmt.setInt(3, teamId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void removeMember(int memberId, int teamId) {
        String sql = "DELETE FROM members WHERE member_id = ? AND team_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            pstmt.setInt(2, teamId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Removes membership of team
    public static void leaveTeam(int userId, int teamId) {
        String sql = "DELETE FROM members WHERE user_id = ? AND team_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, teamId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Checks if user is team leader
    public static boolean isUserLeaderOfTeam(int userId, int teamId) {
        String sql = "SELECT role_id FROM members WHERE user_id = ? AND team_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, teamId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("role_id") == 2; // 2 = leader
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean isUserMemberOfTeam(int userId, int teamId) {
        String sql = "SELECT role_id FROM members WHERE user_id = ? AND team_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, teamId);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public static void deleteTeam(int teamId) {
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            //Deletes all subtasks
            String deleteSubtasks = """
            DELETE FROM subtasks 
            WHERE task_id IN (
                SELECT task_id FROM tasks WHERE team_id = ?
            )
        """;
            PreparedStatement pstmt1 = conn.prepareStatement(deleteSubtasks);
            pstmt1.setInt(1, teamId);
            pstmt1.executeUpdate();

            //Deletes all comments from tasks
            String deleteComments = """
            DELETE FROM task_comments 
            WHERE task_id IN (
                SELECT task_id FROM tasks WHERE team_id = ?
            )
        """;
            PreparedStatement pstmt2 = conn.prepareStatement(deleteComments);
            pstmt2.setInt(1, teamId);
            pstmt2.executeUpdate();

            //Delete's all assignments
            String deleteAssignments = """
            DELETE FROM assigned_tasks 
            WHERE task_id IN (
                SELECT task_id FROM tasks WHERE team_id = ?
            )
        """;
            PreparedStatement pstmt3 = conn.prepareStatement(deleteAssignments);
            pstmt3.setInt(1, teamId);
            pstmt3.executeUpdate();

            //Delete's all tasks
            String deleteTasks = "DELETE FROM tasks WHERE team_id = ?";
            PreparedStatement pstmt4 = conn.prepareStatement(deleteTasks);
            pstmt4.setInt(1, teamId);
            pstmt4.executeUpdate();

            //Deletes all members from team
            String deleteMembers = "DELETE FROM members WHERE team_id = ?";
            PreparedStatement pstmt5 = conn.prepareStatement(deleteMembers);
            pstmt5.setInt(1, teamId);
            pstmt5.executeUpdate();

            //Delete's team
            String deleteTeam = "DELETE FROM teams WHERE team_id = ?";
            PreparedStatement pstmt6 = conn.prepareStatement(deleteTeam);
            pstmt6.setInt(1, teamId);
            pstmt6.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}