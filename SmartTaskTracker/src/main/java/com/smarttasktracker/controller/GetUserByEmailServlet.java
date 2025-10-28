package com.smarttasktracker.controller;

import com.smarttasktracker.dao.UserDAO;
import com.smarttasktracker.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/getUserByEmail")
public class GetUserByEmailServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();  // ✅ Use UserDAO, not TaskService
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String email = request.getParameter("email");  // ✅ Email is a String

        if (email != null && !email.trim().isEmpty()) {
            User user = userDAO.getUserByEmail(email.trim());  // ✅ Correct method

            if (user != null) {
                String json = String.format(
                        "{\"success\":true,\"user\":{\"id\":%d,\"name\":\"%s\",\"email\":\"%s\",\"username\":\"%s\"}}",
                        user.getId(),
                        escapeJson(user.getName()),
                        escapeJson(user.getEmail()),
                        escapeJson(user.getUsername())
                );
                out.print(json);
            } else {
                out.print("{\"success\":false,\"message\":\"User not found\"}");
            }
        } else {
            out.print("{\"success\":false,\"message\":\"Email parameter is required\"}");
        }

        out.flush();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
