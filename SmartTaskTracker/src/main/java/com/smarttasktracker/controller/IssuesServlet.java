package com.smarttasktracker.controller;

import com.smarttasktracker.dao.IssueDAO;
import com.smarttasktracker.dao.TaskDAO;
import com.smarttasktracker.model.Issue;
import com.smarttasktracker.model.Task;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/issues")
public class IssuesServlet extends HttpServlet {

    private IssueDAO issueDAO;
    private TaskDAO taskDAO;

    @Override
    public void init() {
        issueDAO = new IssueDAO();
        taskDAO = new TaskDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        String status = request.getParameter("status");

        List<Issue> issues = null;

        try {
            if (status == null || status.isEmpty() || "all".equalsIgnoreCase(status)) {
                issues = issueDAO.getIssuesByUserId(userId);
                status = "all";
            } else {
                issues = issueDAO.getIssuesByStatus(userId, status);
            }

            // Get user's tasks for the task dropdown in create form
            List<Task> userTasks = taskDAO.getTasksByUserId(userId);

            request.setAttribute("issues", issues);
            request.setAttribute("userTasks", userTasks);
            request.setAttribute("currentStatus", status);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to load issues: " + e.getMessage());
        }

        request.getRequestDispatcher("issues.jsp").forward(request, response);
    }
}
