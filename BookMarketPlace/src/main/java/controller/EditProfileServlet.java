package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import util.DBConnection;

@WebServlet("/EditProfileServlet")
public class EditProfileServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        try {

            String email = request.getParameter("email");
            String name = request.getParameter("name");
            String college = request.getParameter("college");

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "UPDATE users SET name=?, college=? WHERE email=?"
            );

            ps.setString(1, name);
            ps.setString(2, college);
            ps.setString(3, email);

            int rows = ps.executeUpdate();

            if(rows > 0){

                response.sendRedirect("profile.jsp");

            } else {

                response.getWriter().println("Profile update failed");

            }

        } catch(Exception e) {

            e.printStackTrace();

            response.getWriter().println(e.getMessage());
        }
    }
}