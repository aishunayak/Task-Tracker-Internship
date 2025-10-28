package com.smarttasktracker.controller;

import com.smarttasktracker.dao.TaskDAO;
import com.smarttasktracker.model.Task;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/tasks")
public class TasksServlet extends HttpServlet {

    private TaskDAO taskDAO;

    @Override
    public void init() {
        taskDAO = new TaskDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        String status = request.getParameter("status");

        if (status == null || status.isEmpty()) {
            status = "today";
        }

        List<Task> tasks = null;

        try {
            switch (status.toLowerCase()) {
                case "today":
                    tasks = taskDAO.getTodaysTasks(userId);
                    break;
                case "ongoing":
                    tasks = taskDAO.getOngoingTasks(userId);
                    break;
                case "overdue":
                    tasks = taskDAO.getOverdueTasks(userId);
                    break;
                case "scheduled":
                    tasks = taskDAO.getScheduledTasks(userId);
                    break;
                case "completed":
                    tasks = taskDAO.getCompletedTasks(userId);
                    break;
                case "ongoing_with_issue":
                    tasks = taskDAO.getOngoingTasksWithIssues(userId);
                    break;
                default:
                    tasks = taskDAO.getTodaysTasks(userId);
                    status = "today";
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to fetch tasks: " + e.getMessage());
        }

        request.setAttribute("tasks", tasks);
        request.setAttribute("currentStatus", status);

        request.getRequestDispatcher("tasks.jsp").forward(request, response);
    }
}
