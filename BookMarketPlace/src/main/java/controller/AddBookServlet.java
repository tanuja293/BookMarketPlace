package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import util.DBConnection;

@WebServlet("/AddBookServlet")
public class AddBookServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String price = request.getParameter("price");
        String description = request.getParameter("description");

        // ✅ THIS is your image URL from form
        String cover_url = request.getParameter("cover_url");

        HttpSession session = request.getSession();
        String userEmail = (String) session.getAttribute("userEmail");

        System.out.println("IMAGE URL RECEIVED = " + cover_url); // DEBUG

        try {
            Connection con = DBConnection.getConnection();

            if (con == null) {
                response.getWriter().println("DB connection failed");
                return;
            }

            String query =
                "INSERT INTO books(title, author, price, description, cover_url, user_email) VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, price);
            ps.setString(4, description);
            ps.setString(5, cover_url);  // ✅ image saved here
            ps.setString(6, userEmail);

            int rows = ps.executeUpdate();

            System.out.println("ROWS INSERTED = " + rows);

            ps.close();
            con.close();

            if (rows > 0) {
                response.sendRedirect("home.jsp"); // check result here
            } else {
                response.getWriter().println("Book not added");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Error: " + e.getMessage());
        }
    }
}