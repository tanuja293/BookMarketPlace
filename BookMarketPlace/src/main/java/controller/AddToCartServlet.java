package controller;

import java.io.IOException;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import util.DBConnection;

@WebServlet(name = "AddToCartServlet",
            urlPatterns = {"/AddToCartServlet"})

public class AddToCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException, ServletException {

        System.out.println("🔥 ADD TO CART HIT");

        HttpSession session =
                request.getSession();

        // =========================
        // CHECK LOGIN
        // =========================

        String userEmail =

                (String)
                session.getAttribute("userEmail");

        if(userEmail == null){

            response.sendRedirect("login.jsp");
            return;
        }

        // =========================
        // GET BOOK ID
        // =========================

        String idStr =
                request.getParameter("id");

        if(idStr == null ||
           idStr.isEmpty()){

            response.getWriter().println(

                    "❌ No Book ID Received"
            );

            return;
        }

        int bookId =
                Integer.parseInt(idStr);

        try {

            Connection con =
                    DBConnection.getConnection();

            // =========================
            // CHECK IF ITEM EXISTS
            // =========================

            PreparedStatement checkPs =

                    con.prepareStatement(

                    "SELECT * FROM cart " +

                    "WHERE user_email=? " +

                    "AND book_id=?"
                    );

            checkPs.setString(1, userEmail);

            checkPs.setInt(2, bookId);

            ResultSet rs =
                    checkPs.executeQuery();

            // =========================
            // IF EXISTS -> UPDATE QTY
            // =========================

            if(rs.next()){

                PreparedStatement updatePs =

                        con.prepareStatement(

                        "UPDATE cart " +

                        "SET quantity = quantity + 1 " +

                        "WHERE user_email=? " +

                        "AND book_id=?"
                        );

                updatePs.setString(1, userEmail);

                updatePs.setInt(2, bookId);

                updatePs.executeUpdate();

                updatePs.close();

                System.out.println(
                        "✅ Quantity Updated"
                );

            } else {

                // =========================
                // INSERT NEW CART ITEM
                // =========================

                PreparedStatement insertPs =

                        con.prepareStatement(

                        "INSERT INTO cart " +

                        "(user_email, book_id, quantity) " +

                        "VALUES(?,?,?)"
                        );

                insertPs.setString(1, userEmail);

                insertPs.setInt(2, bookId);

                insertPs.setInt(3, 1);

                insertPs.executeUpdate();

                insertPs.close();

                System.out.println(
                        "🛒 New Item Added To Cart"
                );
            }

            rs.close();
            checkPs.close();
            con.close();

            // =========================
            // REDIRECT
            // =========================

            response.sendRedirect(request.getHeader("referer"));

        } catch(Exception e){

            e.printStackTrace();

            response.getWriter().println(

                    "<h2 style='color:red;'>"

                    +

                    "❌ Failed To Add To Cart : "

                    +

                    e.getMessage()

                    +

                    "</h2>"
            );
        }
    }
}