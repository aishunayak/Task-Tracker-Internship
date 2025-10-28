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
import java.io.PrintWriter;

@WebServlet("/toggleCompletion")
public class ToggleCompletionServlet extends HttpServlet {

    private TaskDAO taskDAO;

    @Override
    public void init() {
        taskDAO = new TaskDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setContentType("application/json");
            response.getWriter().print("{\"success\":false,\"message\":\"Please login first\"}");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            int taskId = Integer.parseInt(request.getParameter("taskId"));
            boolean isCompleted = Boolean.parseBoolean(request.getParameter("isCompleted"));

            // Get task details
            Task task = taskDAO.getTaskById(taskId);

            if (task == null) {
                out.print("{\"success\":false,\"message\":\"Task not found\"}");
                return;
            }

            // Check if user is assigned to this task
            boolean isAssigned = false;

            // For SELF assignment, creator can complete by himself
            if ("SELF".equals(task.getAssignmentType()) && task.getCreatedBy() == userId) {
                isAssigned = true;
            } else {
                // For INDIVIDUAL/GROUP, check task_assignments table
                isAssigned = taskDAO.isUserAssignedToTask(taskId, userId);
            }

            if (!isAssigned) {
                out.print("{\"success\":false,\"message\":\"You are not assigned to this task\"}");
                return;
            }

            // Mark as completed
            boolean success = taskDAO.markTaskAsCompleted(taskId);

            if (success) {
                out.print("{\"success\":true,\"message\":\"Task marked as completed\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Failed to update task\"}");
            }

        } catch (NumberFormatException e) {
            out.print("{\"success\":false,\"message\":\"Invalid task ID\"}");
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"message\":\"Error: " + e.getMessage() + "\"}");
        }

        out.flush();
    }
}
