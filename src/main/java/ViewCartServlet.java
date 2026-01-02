import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ViewCart")
public class ViewCartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendRedirect("signin.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userid");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT c.cart_id, t.id AS ticket_id, t.movie_name, " +
                 "t.theatre_name, t.price, c.status " +
                 "FROM Cart c JOIN Tickets t ON c.ticket_id = t.id " +
                 "WHERE c.user_id = ?")) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            request.setAttribute("cartRS", rs);
            request.getRequestDispatcher("ViewCart.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Internal server error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendRedirect("signin.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userid");

        String cartParam = request.getParameter("cartId");
        if (cartParam == null || !cartParam.matches("\\d+")) {
            response.sendError(400, "Invalid cart id");
            return;
        }

        int cartId = Integer.parseInt(cartParam);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement delete = conn.prepareStatement(
                 "DELETE FROM Cart WHERE cart_id=? AND user_id=? AND status='PENDING'")) {

            delete.setInt(1, cartId);
            delete.setInt(2, userId);

            int rows = delete.executeUpdate();

            if (rows == 0) {
                response.getWriter().println("Cannot remove purchased ticket!");
            } else {
                response.sendRedirect("ViewCart");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Internal server error");
        }
    }
}

