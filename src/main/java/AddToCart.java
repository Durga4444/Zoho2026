/*import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/AddToCart")
public class AddToCart extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Login required");
            return;
        }

        int userId = (Integer) session.getAttribute("userid");
        String ticketParam = request.getParameter("ticketId");

        if (ticketParam == null || !ticketParam.matches("\\d+")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid ticket ID");
            return;
        }

        int ticketId = Integer.parseInt(ticketParam);

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sql = "INSERT INTO Cart(user_id, ticket_id, status) " +
                         "SELECT ?, ?, 'PENDING' " +
                         "WHERE NOT EXISTS ( " +
                         "  SELECT 1 FROM Cart WHERE user_id=? AND ticket_id=? AND status IN ('PENDING','PURCHASED') " +
                         ")";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, ticketId);
                ps.setInt(3, userId);
                ps.setInt(4, ticketId);

                int rows = ps.executeUpdate();
                if (rows == 0) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().println("Ticket is already in your cart or already purchased.");
                    conn.rollback();
                    return;
                }
                conn.commit();
                response.getWriter().println("Ticket added to cart successfully!");
            } catch (Exception e) {
               e.printStackTrace();
            } 
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
             response.sendRedirect("ViewCart");
    }
}
 */


import java.io.IOException;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/AddToCart")
public class AddToCart extends HttpServlet {

    private static final long LOCK_TIME_MS = 10 * 60 * 1000;   
    private static final long CUTOFF_TIME_MS = 30 * 60 * 1000; 

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendError(403, "Login required");
            return;
        }

        int userId = (Integer) session.getAttribute("userid");
        String ticketParam = request.getParameter("ticketId");

        if (ticketParam == null || !ticketParam.matches("\\d+")) {
            response.sendError(400, "Invalid ticket ID");
            return;
        }

        int ticketId = Integer.parseInt(ticketParam);

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 
            PreparedStatement quotaStmt = conn.prepareStatement(
                    "SELECT COUNT(*) FROM Cart WHERE user_id=? AND status='PENDING'"
            );
            quotaStmt.setInt(1, userId);
            ResultSet quotaRs = quotaStmt.executeQuery();
            quotaRs.next();
            if (quotaRs.getInt(1) >= 5) {
                response.sendError(403, "Lock limit reached (max 5 tickets)");
                conn.rollback();
                return;
            }

            PreparedStatement checkStmt = conn.prepareStatement(
                    "SELECT t.show_time, c.locked_at " +
                    "FROM Tickets t " +
                    "LEFT JOIN Cart c ON t.id=c.ticket_id AND c.status='PENDING' " +
                    "WHERE t.id=? FOR UPDATE"
            );
            checkStmt.setInt(1, ticketId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                response.sendError(404, "Ticket not found");
                conn.rollback();
                return;
            }

            Timestamp showTime = rs.getTimestamp("show_time");
            Timestamp lockedAt = rs.getTimestamp("locked_at");
            long now = System.currentTimeMillis();

            if (showTime.getTime() - now < CUTOFF_TIME_MS) {
                response.sendError(403, "Booking closed");
                conn.rollback();
                return;
            }

            if (lockedAt != null && now - lockedAt.getTime() < LOCK_TIME_MS) {
                response.sendError(409, "Ticket already locked");
                conn.rollback();
                return;
            }

            PreparedStatement clearStmt = conn.prepareStatement(
                    "DELETE FROM Cart WHERE ticket_id=? AND status='PENDING' " +
                    "AND locked_at < NOW() - INTERVAL 10 MINUTE"
            );
            clearStmt.setInt(1, ticketId);
            clearStmt.executeUpdate();

            PreparedStatement insertStmt = conn.prepareStatement(
                    "INSERT INTO Cart(user_id, ticket_id, status, locked_at) " +
                    "VALUES (?, ?, 'PENDING', NOW())"
            );
            insertStmt.setInt(1, userId);
            insertStmt.setInt(2, ticketId);
            insertStmt.executeUpdate();

            conn.commit();

            response.getWriter().println("Ticket locked for 10 minutes");

        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback(); 
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            response.sendError(500, "Server error");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
