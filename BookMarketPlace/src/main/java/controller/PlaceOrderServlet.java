package controller;

import java.io.IOException;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import util.DBConnection;

@WebServlet("/PlaceOrderServlet")
public class PlaceOrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession();

        // =========================
        // CHECK LOGIN
        // =========================

        String email =

                (String)
                session.getAttribute("userEmail");

        if(email == null){

            response.sendRedirect("login.jsp");
            return;
        }

        // =========================
        // GET FORM DATA
        // =========================

        String name =
                request.getParameter("name");

        String address =
                request.getParameter("address");

        String phone =
                request.getParameter("phone");

        String payment =
                request.getParameter("paymentMethod");

        try {

            Connection con =
                    DBConnection.getConnection();

            // =========================
            // STEP 1 : INSERT ORDER
            // =========================

            String orderSql =

                    "INSERT INTO orders " +

                    "(user_email, name, address, " +

                    "phone, payment_method, status) " +

                    "VALUES(?,?,?,?,?,?)";

            PreparedStatement ps =

                    con.prepareStatement(
                            orderSql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            ps.setString(1, email);

            ps.setString(2, name);

            ps.setString(3, address);

            ps.setString(4, phone);

            ps.setString(5, payment);

            ps.setString(6, "PLACED");

            ps.executeUpdate();

            // =========================
            // STEP 2 : GET ORDER ID
            // =========================

            ResultSet rs =
                    ps.getGeneratedKeys();

            int orderId = -1;

            if(rs.next()){

                orderId = rs.getInt(1);
            }

            rs.close();
            ps.close();

            // =========================
            // STEP 3 : FETCH CART ITEMS
            // FROM DATABASE
            // =========================

            PreparedStatement cartPs =

                    con.prepareStatement(

                    "SELECT * FROM cart " +

                    "WHERE user_email=?"
                    );

            cartPs.setString(1, email);

            ResultSet cartRs =
                    cartPs.executeQuery();

            // =========================
            // INSERT ORDER ITEMS
            // =========================

            String itemSql =

                    "INSERT INTO order_items " +

                    "(order_id, book_id, quantity, price) " +

                    "VALUES(?,?,?,?)";

            PreparedStatement itemPs =
                    con.prepareStatement(itemSql);

            while(cartRs.next()){

                int bookId =
                        cartRs.getInt("book_id");

                int qty =
                        cartRs.getInt("quantity");

                // =========================
                // FETCH BOOK PRICE
                // =========================

                PreparedStatement bookPs =

                        con.prepareStatement(

                        "SELECT price " +

                        "FROM books WHERE id=?"
                        );

                bookPs.setInt(1, bookId);

                ResultSet bookRs =
                        bookPs.executeQuery();

                double price = 0;

                if(bookRs.next()){

                    price =
                            bookRs.getDouble("price");
                }

                // =========================
                // ADD TO BATCH
                // =========================

                itemPs.setInt(1, orderId);

                itemPs.setInt(2, bookId);

                itemPs.setInt(3, qty);

                itemPs.setDouble(4, price);

                itemPs.addBatch();

                bookRs.close();
                bookPs.close();
            }

            // EXECUTE BATCH

            itemPs.executeBatch();

            itemPs.close();

            cartRs.close();
            cartPs.close();

            // =========================
            // STEP 4 : CLEAR CART
            // =========================

            PreparedStatement clearPs =

                    con.prepareStatement(

                    "DELETE FROM cart " +

                    "WHERE user_email=?"
                    );

            clearPs.setString(1, email);

            clearPs.executeUpdate();

            clearPs.close();

            // =========================
            // CLOSE CONNECTION
            // =========================

            con.close();

            // =========================
            // STEP 5 : SUCCESS PAGE
            // =========================

            response.sendRedirect("orderSuccess.jsp");

        } catch(Exception e){

            e.printStackTrace();

            response.getWriter().println(

                    "<h2 style='color:red;" +

                    "font-family:Arial;'>"

                    +

                    "❌ Order Failed : "

                    +

                    e.getMessage()

                    +

                    "</h2>"
            );
        }
    }
}