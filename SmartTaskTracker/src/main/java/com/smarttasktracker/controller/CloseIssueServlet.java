package com.smarttasktracker.controller;

import com.smarttasktracker.dao.IssueDAO;
import com.smarttasktracker.model.Issue;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/closeIssue")
public class CloseIssueServlet extends HttpServlet {

    private IssueDAO issueDAO;

    @Override
    public void init() {
        issueDAO = new IssueDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");

        try {
            int issueId = Integer.parseInt(request.getParameter("issueId"));

            // getting detail from here
            Issue issue = issueDAO.getIssueById(issueId);

            if (issue == null) {
                response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Issue not found", "UTF-8"));
                return;
            }

            // Check if user is assigned to this issue
            boolean isAssigned = false;

            // For SELF assignment, creator can close
            if ("SELF".equals(issue.getAssignmentType()) && issue.getCreatedBy() == userId) {
                isAssigned = true;
            } else {
                // For INDIVIDUAL/GROUP
                isAssigned = issueDAO.isUserAssignedToIssue(issueId, userId);
            }

            if (!isAssigned) {
                response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("You are not assigned to this issue", "UTF-8"));
                return;
            }

            // Close issue
            boolean success = issueDAO.closeIssue(issueId);

            if (success) {
                response.sendRedirect("issues?success=" + java.net.URLEncoder.encode("Issue closed successfully", "UTF-8"));
            } else {
                response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Failed to close issue", "UTF-8"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), "UTF-8"));
        }
    }
}
