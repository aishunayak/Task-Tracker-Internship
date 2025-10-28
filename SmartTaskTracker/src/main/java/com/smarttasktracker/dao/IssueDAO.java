package com.smarttasktracker.dao;

import com.smarttasktracker.model.Issue;
import com.smarttasktracker.model.User;
import com.smarttasktracker.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IssueDAO {

    private UserDAO userDAO = new UserDAO();

    // CREATE ISSUE
    public int createIssue(Issue issue) {
        String sql = "INSERT INTO issues (issue_name, task_id, priority, assignment_type, " +
                "status, description, created_by) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, issue.getIssueName());
            stmt.setObject(2, issue.getTaskId());
            stmt.setString(3, issue.getPriority());
            stmt.setString(4, issue.getAssignmentType());
            stmt.setString(5, issue.getStatus());
            stmt.setString(6, issue.getDescription());
            stmt.setInt(7, issue.getCreatedBy());

            int result = stmt.executeUpdate();

            if (result > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1); // Return issue ID
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating issue: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    // ASSIGN MEMBERS TO ISSUE
    public boolean assignMembersToIssue(int issueId, List<Integer> userIds) {
        String sql = "INSERT INTO issue_assignments (issue_id, user_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            for (Integer userId : userIds) {
                stmt.setInt(1, issueId);
                stmt.setInt(2, userId);
                stmt.addBatch();
            }

            stmt.executeBatch();
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Error assigning members to issue: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // GET ASSIGNED MEMBERS FOR ISSUE
    public List<User> getAssignedMembers(int issueId) {
        List<User> members = new ArrayList<>();
        String sql = "SELECT u.* FROM users u " +
                "INNER JOIN issue_assignments ia ON u.id = ia.user_id " +
                "WHERE ia.issue_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setUsername(rs.getString("username"));
                members.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching assigned members: " + e.getMessage());
            e.printStackTrace();
        }

        return members;
    }

    // CHECK IF USER IS ASSIGNED TO ISSUE
    public boolean isUserAssignedToIssue(int issueId, int userId) {
        String sql = "SELECT COUNT(*) FROM issue_assignments WHERE issue_id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            stmt.setInt(2, userId);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking user assignment: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // GET ALL ISSUES FOR USER
    public List<Issue> getIssuesByUserId(int userId) {
        List<Issue> issues = new ArrayList<>();
        String sql = "SELECT i.*, u.name as creator_name, u.email as creator_email, " +
                "t.title as task_title FROM issues i " +
                "LEFT JOIN users u ON i.created_by = u.id " +
                "LEFT JOIN tasks t ON i.task_id = t.id " +
                "WHERE (i.created_by = ? OR i.id IN " +
                "(SELECT issue_id FROM issue_assignments WHERE user_id = ?)) " +
                "AND i.is_deleted = false " +
                "ORDER BY i.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Issue issue = extractIssueFromResultSet(rs);
                issue.setAssignedMembers(getAssignedMembers(issue.getId()));
                issues.add(issue);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching issues: " + e.getMessage());
            e.printStackTrace();
        }

        return issues;
    }

    // GET ISSUES BY STATUS
    public List<Issue> getIssuesByStatus(int userId, String status) {
        List<Issue> issues = new ArrayList<>();
        String sql = "SELECT i.*, u.name as creator_name, u.email as creator_email, " +
                "t.title as task_title FROM issues i " +
                "LEFT JOIN users u ON i.created_by = u.id " +
                "LEFT JOIN tasks t ON i.task_id = t.id " +
                "WHERE (i.created_by = ? OR i.id IN " +
                "(SELECT issue_id FROM issue_assignments WHERE user_id = ?)) " +
                "AND i.is_deleted = false AND i.status = ? " +
                "ORDER BY i.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setString(3, status.toUpperCase());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Issue issue = extractIssueFromResultSet(rs);
                issue.setAssignedMembers(getAssignedMembers(issue.getId()));
                issues.add(issue);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching issues by status: " + e.getMessage());
            e.printStackTrace();
        }

        return issues;
    }

    // GET ISSUE BY ID
    public Issue getIssueById(int issueId) {
        String sql = "SELECT i.*, u.name as creator_name, u.email as creator_email, " +
                "t.title as task_title FROM issues i " +
                "LEFT JOIN users u ON i.created_by = u.id " +
                "LEFT JOIN tasks t ON i.task_id = t.id " +
                "WHERE i.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Issue issue = extractIssueFromResultSet(rs);
                issue.setAssignedMembers(getAssignedMembers(issue.getId()));
                return issue;
            }
        } catch (SQLException e) {
            System.err.println("Error fetching issue: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // CLOSE ISSUE
    public boolean closeIssue(int issueId) {
        String sql = "UPDATE issues SET status = 'CLOSE', updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error closing issue: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // DELETE ISSUE (SOFT DELETE)
    public boolean deleteIssue(int issueId) {
        String sql = "UPDATE issues SET is_deleted = true, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, issueId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting issue: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // EXTRACT ISSUE FROM RESULTSET
    private Issue extractIssueFromResultSet(ResultSet rs) throws SQLException {
        Issue issue = new Issue();
        issue.setId(rs.getInt("id"));
        issue.setIssueName(rs.getString("issue_name"));
        issue.setTaskId((Integer) rs.getObject("task_id"));
        issue.setTaskTitle(rs.getString("task_title"));
        issue.setDepartment(rs.getString("department"));
        issue.setPriority(rs.getString("priority"));
        issue.setStatus(rs.getString("status"));
        issue.setDescription(rs.getString("description"));
        issue.setAssignmentType(rs.getString("assignment_type"));
        issue.setAssignedTo((Integer) rs.getObject("assigned_to"));
        issue.setCreatedBy(rs.getInt("created_by"));
        issue.setCreatedAt(rs.getTimestamp("created_at"));
        issue.setUpdatedAt(rs.getTimestamp("updated_at"));
        issue.setStartDate(rs.getTimestamp("start_date"));
        issue.setDeleted(rs.getBoolean("is_deleted"));
        issue.setCreatorName(rs.getString("creator_name"));
        issue.setCreatorEmail(rs.getString("creator_email"));
        return issue;
    }
}
