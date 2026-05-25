package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import util.DBConnection;

@WebServlet("/DeleteBookServlet")
public class DeleteBookServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        try {

            int bookId = Integer.parseInt(
                request.getParameter("bookId")
            );

            HttpSession session = request.getSession();

            String email = (String)
                    session.getAttribute("userEmail");

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM books WHERE id=? AND user_email=?"
            );

            ps.setInt(1, bookId);
            ps.setString(2, email);

            ps.executeUpdate();

            response.sendRedirect("profile.jsp");

        } catch(Exception e) {

            e.printStackTrace();

            response.getWriter().println(e.getMessage());
        }
    }
}