package lt.viko.eif.jkulbokas.Database_files;

import lt.viko.eif.jkulbokas.Models.Invitation;
import lt.viko.eif.jkulbokas.Models.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all invitation-related database operations.
 * Invitation types:
 * 1 = Team Invite
 * 2 = Team Member Request
 * 3 = Promote to Team Leader
 * 4 = Remove from Team
 * 5 = Organisation Invite
 * 6 = Promote to Organisation Leader
 * 7 = Remove from Organisation
 */
public class InvitationDatabase {

    //Invite to team
    public static void sendTeamInvite(int receiverId, int teamId) {
        String sql = """
            INSERT INTO invitations (
                sender_id,
                receiver_id,
                team_id,
                invitation_type_id,
                invitation_status_id
            )
            VALUES (?, ?, ?, 1, 1)
        """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Session.getUser());
            pstmt.setInt(2, receiverId);
            pstmt.setInt(3, teamId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Gets all invitations
    public static List<Invitation> getUserInvitations() {
        List<Invitation> list = new ArrayList<>();

        String sql = """
        SELECT i.invitation_id, u.user_name, COALESCE(t.name, o.name) as target_name
        FROM invitations i
        JOIN user u ON i.sender_id = u.user_id
        LEFT JOIN teams t ON i.team_id = t.team_id
        LEFT JOIN organisations o ON i.organisation_id = o.organisation_id
        WHERE i.receiver_id = ?
        AND i.invitation_status_id = 1
    """;

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Session.getUser());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Invitation(
                        rs.getInt("invitation_id"),
                        rs.getString("user_name"),
                        rs.getString("target_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void acceptInvitation(int inviteId) {
        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);

            //Get invitation details
            PreparedStatement get = conn.prepareStatement(
                    "SELECT team_id, organisation_id FROM invitations WHERE invitation_id = ?");
            get.setInt(1, inviteId);
            ResultSet rs = get.executeQuery();

            if (!rs.next()) {
                System.err.println("Invitation not found");
                return;
            }

            int teamId = rs.getInt("team_id");
            int organisationId = rs.getInt("organisation_id");

            //If it's a team invite add as member
            if (teamId > 0) {
                PreparedStatement add = conn.prepareStatement(
                        "INSERT INTO members(user_id, team_id, role_id) VALUES(?, ?, 1)");
                add.setInt(1, Session.getUser());
                add.setInt(2, teamId);
                add.executeUpdate();
            }

            //If it's an organisation invite
            // Add as MEMBER (role_id = 1)
            if (organisationId > 0) {
                PreparedStatement add = conn.prepareStatement(
                        "INSERT INTO members(user_id, organisation_id, role_id) VALUES(?, ?, 1)");
                add.setInt(1, Session.getUser());
                add.setInt(2, organisationId);
                add.executeUpdate();
            }

            //Update status to accepted
            PreparedStatement update = conn.prepareStatement(
                    "UPDATE invitations SET invitation_status_id = 2 WHERE invitation_id = ?");
            update.setInt(1, inviteId);
            update.executeUpdate();

            conn.commit();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void rejectInvitation(int inviteId) {
        String sql = "UPDATE invitations SET invitation_status_id = 3 WHERE invitation_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, inviteId);
            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
