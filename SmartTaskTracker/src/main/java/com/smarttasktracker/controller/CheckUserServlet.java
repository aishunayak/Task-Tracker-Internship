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

@WebServlet("/checkUser")
public class CheckUserServlet extends HttpServlet {

    private UserDAO userDAO;  // ✅ Changed from TaskService to UserDAO

    @Override
    public void init() {
        userDAO = new UserDAO();  // ✅ Initialize UserDAO
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        if (email == null || email.trim().isEmpty()) {
            out.print("{\"exists\": false, \"message\": \"Email is required\"}");
            return;
        }

        User user = userDAO.getUserByEmail(email);  // ✅ Now userDAO is properly declared

        if (user != null) {
            // Escape JSON properly
            String name = escapeJson(user.getName());
            String userEmail = escapeJson(user.getEmail());
            out.print("{\"exists\": true, \"name\": \"" + name + "\", \"email\": \"" + userEmail + "\"}");
        } else {
            out.print("{\"exists\": false, \"message\": \"User not found\"}");
        }

        out.flush();
    }

    // Helper method to escape special characters in JSON
    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
