package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        // Get existing session
        HttpSession session = request.getSession(false);

        // Invalidate session if exists
        if(session != null) {
            session.invalidate();
        }

        // Redirect to register page
        response.sendRedirect("register.jsp");
    }
}