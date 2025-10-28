package com.smarttasktracker.controller;

import com.smarttasktracker.dao.TaskDAO;
import com.smarttasktracker.dao.UserDAO;
import com.smarttasktracker.model.Task;
import com.smarttasktracker.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/createTask")
@MultipartConfig
public class CreateTaskServlet extends HttpServlet {

    private TaskDAO taskDAO;
    private UserDAO userDAO;
    private static final String UPLOAD_DIR = "uploads";

    @Override
    public void init() {
        taskDAO = new TaskDAO();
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
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String priority = request.getParameter("priority");
            String assignmentType = request.getParameter("assignmentType");
            String memberEmailsStr = request.getParameter("memberEmails");

            // Validate required fields
            if (title == null || title.trim().isEmpty()) {
                response.sendRedirect("tasks?error=Title is required");
                return;
            }

            if (assignmentType == null || assignmentType.trim().isEmpty()) {
                response.sendRedirect("tasks?error=Assignment type is required");
                return;
            }

            // Handle file upload
            String filePath = null;
            Part filePart = request.getPart("file");
            if (filePart != null && filePart.getSize() > 0) {
                String fileName = getFileName(filePart);
                String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;

                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdir();
                }

                String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                filePath = UPLOAD_DIR + File.separator + uniqueFileName;
                filePart.write(uploadPath + File.separator + uniqueFileName);
            }

            // Parse dates
            Timestamp startDate = null;
            Timestamp endDate = null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

            if (startDateStr != null && !startDateStr.isEmpty()) {
                startDate = new Timestamp(sdf.parse(startDateStr).getTime());
            }

            if (endDateStr != null && !endDateStr.isEmpty()) {
                endDate = new Timestamp(sdf.parse(endDateStr).getTime());
            }

            // Determine status
            String status = "PENDING";
            if (startDate != null && endDate != null) {
                long currentTime = System.currentTimeMillis();
                if (startDate.getTime() <= currentTime && endDate.getTime() >= currentTime) {
                    status = "IN_PROGRESS";
                } else if (startDate.getTime() > currentTime) {
                    status = "PENDING";
                }
            }

            // Create task object
            Task task = new Task();
            task.setTitle(title);
            task.setDescription(description);
            task.setFilePath(filePath);
            task.setStartDate(startDate);
            task.setEndDate(endDate);
            task.setPriority(priority != null ? priority : "MEDIUM");
            task.setAssignmentType(assignmentType);
            task.setCreatedBy(userId);
            task.setStatus(status);

            // Create task in database
            int taskId = taskDAO.createTask(task);

            if (taskId > 0) {
                // Handle member assignments
                List<Integer> memberIds = new ArrayList<>();

                if ("INDIVIDUAL".equals(assignmentType) || "GROUP".equals(assignmentType)) {
                    if (memberEmailsStr != null && !memberEmailsStr.trim().isEmpty()) {
                        String[] emails = memberEmailsStr.split(",");

                        // Limit to 1 for INDIVIDUAL, 5 for GROUP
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
                    taskDAO.assignMembersToTask(taskId, memberIds);
                }

                response.sendRedirect("tasks?success=Task created successfully");
            } else {
                response.sendRedirect("tasks?error=Failed to create task");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("tasks?error=Error creating task: " + e.getMessage());
        }
    }

    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        String[] tokens = contentDisposition.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return "";
    }
}
