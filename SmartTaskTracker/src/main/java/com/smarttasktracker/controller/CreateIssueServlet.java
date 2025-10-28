package com.smarttasktracker.controller;

import com.smarttasktracker.dao.IssueDAO;
import com.smarttasktracker.dao.UserDAO;
import com.smarttasktracker.model.Issue;
import com.smarttasktracker.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/createIssue")
public class CreateIssueServlet extends HttpServlet {

    private IssueDAO issueDAO;
    private UserDAO userDAO;

    @Override
    public void init() {
        issueDAO = new IssueDAO();
        userDAO = new UserDAO();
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
            // Get form data
            String issueName = request.getParameter("issueName");
            String taskIdStr = request.getParameter("taskId");
            String priority = request.getParameter("priority");
            String assignmentType = request.getParameter("assignmentType");
            String description = request.getParameter("description");
            String memberEmailsStr = request.getParameter("memberEmails");

            // Validate
            if (issueName == null || issueName.trim().isEmpty()) {
                response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Issue name is required", "UTF-8"));
                return;
            }

            if (assignmentType == null || assignmentType.trim().isEmpty()) {
                response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Assignment type is required", "UTF-8"));
                return;
            }

            // Crt isue obj
            Issue issue = new Issue();
            issue.setIssueName(issueName);
            issue.setTaskId(taskIdStr != null && !taskIdStr.isEmpty() ? Integer.parseInt(taskIdStr) : null);
            issue.setPriority(priority != null ? priority : "MEDIUM");
            issue.setAssignmentType(assignmentType);
            issue.setStatus("OPEN");
            issue.setDescription(description);
            issue.setCreatedBy(userId);

            // Create iss in db
            int issueId = issueDAO.createIssue(issue);

            if (issueId > 0) {
                List<Integer> memberIds = new ArrayList<>();

                if ("INDIVIDUAL".equals(assignmentType) || "GROUP".equals(assignmentType)) {
                    if (memberEmailsStr != null && !memberEmailsStr.trim().isEmpty()) {
                        String[] emails = memberEmailsStr.split(",");

                        int maxMembers = "INDIVIDUAL".equals(assignmentType) ? 1 : 5;
                        int count = 0;

                        for (String email : emails) {
                            if (count >= maxMembers) break;

                            email = email.trim();
                            if (!email.isEmpty()) {
                                User user = userDAO.getUserByEmail(email);
                                if (user != null) {
                                    memberIds.add(user.getId());
                                    count++;
                                }
                            }
                        }
                    }
                }

                // Assign members if any
                if (!memberIds.isEmpty()) {
                    issueDAO.assignMembersToIssue(issueId, memberIds);
                }

                response.sendRedirect("issues?success=" + java.net.URLEncoder.encode("Issue created successfully", "UTF-8"));
            } else {
                response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Failed to create issue", "UTF-8"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("issues?error=" + java.net.URLEncoder.encode("Error: " + e.getMessage(), "UTF-8"));
        }
    }
}
