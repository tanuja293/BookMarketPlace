package controller;

import java.io.IOException;
import java.sql.*;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import util.DBConnection;

@WebServlet("/RemoveFromCartServlet")
public class RemoveFromCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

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

                    "❌ Invalid Book ID"
            );

            return;
        }

        int bookId =
                Integer.parseInt(idStr);

        try {

            Connection con =
                    DBConnection.getConnection();

            // =========================
            // CHECK CURRENT QUANTITY
            // =========================

            PreparedStatement checkPs =

                    con.prepareStatement(

                    "SELECT quantity FROM cart " +

                    "WHERE user_email=? " +

                    "AND book_id=?"
                    );

            checkPs.setString(1, userEmail);

            checkPs.setInt(2, bookId);

            ResultSet rs =
                    checkPs.executeQuery();

            if(rs.next()){

                int qty =
                        rs.getInt("quantity");

                // =========================
                // DECREASE QUANTITY
                // =========================

                if(qty > 1){

                    PreparedStatement updatePs =

                            con.prepareStatement(

                            "UPDATE cart " +

                            "SET quantity = quantity - 1 " +

                            "WHERE user_email=? " +

                            "AND book_id=?"
                            );

                    updatePs.setString(1, userEmail);

                    updatePs.setInt(2, bookId);

                    updatePs.executeUpdate();

                    updatePs.close();

                    System.out.println(
                            "➖ Quantity Decreased"
                    );

                } else {

                    // =========================
                    // REMOVE ITEM COMPLETELY
                    // =========================

                    PreparedStatement deletePs =

                            con.prepareStatement(

                            "DELETE FROM cart " +

                            "WHERE user_email=? " +

                            "AND book_id=?"
                            );

                    deletePs.setString(1, userEmail);

                    deletePs.setInt(2, bookId);

                    deletePs.executeUpdate();

                    deletePs.close();

                    System.out.println(
                            "🗑 Item Removed From Cart"
                    );
                }
            }

            rs.close();
            checkPs.close();
            con.close();

            // =========================
            // REDIRECT
            // =========================

            response.sendRedirect("cart.jsp");

        } catch(Exception e){

            e.printStackTrace();

            response.getWriter().println(

                    "<h2 style='color:red;'>"

                    +

                    "❌ Failed To Remove Item : "

                    +

                    e.getMessage()

                    +

                    "</h2>"
            );
        }
    }
}