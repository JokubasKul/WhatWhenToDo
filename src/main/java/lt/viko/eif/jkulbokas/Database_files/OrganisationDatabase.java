package lt.viko.eif.jkulbokas.Database_files;

import lt.viko.eif.jkulbokas.Models.Organisation;
import lt.viko.eif.jkulbokas.Models.Member;
import lt.viko.eif.jkulbokas.Models.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class OrganisationDatabase {

    public static void createOrganisation(String name) {
        String insertOrg = "INSERT INTO organisations(name, owner_id) VALUES(?, ?)";//Creates organisations
        String addMember = "INSERT INTO members(user_id, organisation_id, role_id) VALUES(?, ?, ?)";//Makes creator leader

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            int userId = Session.getUser();

            //Create's organisation
            PreparedStatement orgStmt = conn.prepareStatement(insertOrg, Statement.RETURN_GENERATED_KEYS);
            orgStmt.setString(1, name);
            orgStmt.setInt(2, userId);
            orgStmt.executeUpdate();

            ResultSet rs = orgStmt.getGeneratedKeys();
            rs.next();
            int orgId = rs.getInt(1);

            //Makes owner the organisation leader
            PreparedStatement memberStmt = conn.prepareStatement(addMember);
            memberStmt.setInt(1, userId);
            memberStmt.setInt(2, orgId);
            memberStmt.setInt(3, 3); // 3 = organisation leader
            memberStmt.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Organisation> getUserOrganisations() {
        List<Organisation> list = new ArrayList<>();

        String sql = """
        SELECT DISTINCT o.organisation_id, o.name, u.user_name
        FROM organisations o
        JOIN user u ON o.owner_id = u.user_id
        LEFT JOIN members m ON o.organisation_id = m.organisation_id
        WHERE o.owner_id = ?
        OR m.user_id = ?
        ORDER BY o.name ASC
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Session.getUser());
            pstmt.setInt(2, Session.getUser());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Organisation(
                        rs.getInt("organisation_id"),
                        rs.getString("name"),
                        rs.getString("user_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static List<Member> getOrganisationMembers(int organisationId) {
        List<Member> list = new ArrayList<>();

        String sql = """
        SELECT DISTINCT m.member_id, u.user_name, r.role
        FROM members m
        JOIN user u ON m.user_id = u.user_id
        JOIN roles r ON m.role_id = r.role_id
        WHERE m.organisation_id = ?
        ORDER BY r.role_id DESC, u.user_name ASC
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, organisationId);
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

    public static void sendOrganisationInvite(int receiverId, int organisationId) {
        String sql = """
        INSERT INTO invitations (
            sender_id,
            receiver_id,
            organisation_id,
            invitation_type_id,
            invitation_status_id
        )
        VALUES (?, ?, ?, 5, 1)
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Session.getUser());
            pstmt.setInt(2, receiverId);
            pstmt.setInt(3, organisationId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            System.err.println("Error sending organisation invite");
            e.printStackTrace();
        }
    }

    //Promoting/demoting
    public static void updateMemberRole(int memberId, int organisationId, int roleId) {
        String sql = "UPDATE members SET role_id = ? WHERE member_id = ? AND organisation_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roleId);
            pstmt.setInt(2, memberId);
            pstmt.setInt(3, organisationId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void removeMember(int memberId, int organisationId) {
        String sql = "DELETE FROM members WHERE member_id = ? AND organisation_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            pstmt.setInt(2, organisationId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isUserLeaderOfOrganisation(int userId, int organisationId) {
        String sql = "SELECT role_id FROM members WHERE user_id = ? AND organisation_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, organisationId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int roleId = rs.getInt("role_id");
                return roleId == 3; // 3 = organisation leader
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Leave organisation (remove user from all teams in it too).
     */
    public static void leaveOrganisation(int userId, int organisationId) {
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            // Remove from all teams in this organisation
            String deleteTeamMembers = """
                DELETE FROM members 
                WHERE user_id = ? 
                AND team_id IN (
                    SELECT team_id FROM teams WHERE organisation_id = ?
                )
            """;

            PreparedStatement pstmt1 = conn.prepareStatement(deleteTeamMembers);
            pstmt1.setInt(1, userId);
            pstmt1.setInt(2, organisationId);
            pstmt1.executeUpdate();

            // Remove from organisation
            String deleteOrgMember = "DELETE FROM members WHERE user_id = ? AND organisation_id = ?";
            PreparedStatement pstmt2 = conn.prepareStatement(deleteOrgMember);
            pstmt2.setInt(1, userId);
            pstmt2.setInt(2, organisationId);
            pstmt2.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteOrganisation(int organisationId) {
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            //Deletes all members of organisation's teams
            String deleteTeamMembers = """
            DELETE FROM members 
            WHERE team_id IN (
                SELECT team_id FROM teams WHERE organisation_id = ?
            )
        """;

            PreparedStatement pstmt1 = conn.prepareStatement(deleteTeamMembers);
            pstmt1.setInt(1, organisationId);
            pstmt1.executeUpdate();

            //Delete's all organisation's teams
            String deleteTeams = "DELETE FROM teams WHERE organisation_id = ?";
            PreparedStatement pstmt2 = conn.prepareStatement(deleteTeams);
            pstmt2.setInt(1, organisationId);
            pstmt2.executeUpdate();

            //Deletes all members
            String deleteOrgMembers = "DELETE FROM members WHERE organisation_id = ?";
            PreparedStatement pstmt3 = conn.prepareStatement(deleteOrgMembers);
            pstmt3.setInt(1, organisationId);
            pstmt3.executeUpdate();

            //Deletes the organisation
            String deleteOrg = "DELETE FROM organisations WHERE organisation_id = ?";
            PreparedStatement pstmt4 = conn.prepareStatement(deleteOrg);
            pstmt4.setInt(1, organisationId);
            pstmt4.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
