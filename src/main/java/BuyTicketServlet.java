/*import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.UUID;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/BuyTicketServlet")
public class BuyTicketServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession se = request.getSession(false);
        if (se == null || se.getAttribute("userid") == null) {
            response.sendRedirect(request.getContextPath() + "/SignIn.jsp");
            return;
        }

        int ticketId = Integer.parseInt(request.getParameter("ticketId"));
        int userId = (Integer) se.getAttribute("userid");

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Tickets WHERE id = ?");
            ps.setInt(1, ticketId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                response.sendError(404);
                return;
            }

            Timestamp showTime = rs.getTimestamp("show_time");
            String status = rs.getString("status");
            int ownerId = rs.getInt("owner_id");

            if (showTime.before(new Timestamp(System.currentTimeMillis()))) {
                response.sendError(400, "Show time passed");
                return;
            }

            if (!"available".equals(status)) {
                response.sendError(400, "Ticket unavailable");
                return;
            }

            PreparedStatement up = conn.prepareStatement("UPDATE Tickets SET status='sold' WHERE id=?");
            up.setInt(1, ticketId);
            up.executeUpdate();

            PreparedStatement ins = conn.prepareStatement("INSERT INTO sellings(buyer_id, seller_id, ticket_id) VALUES (?, ?, ?)");
            ins.setInt(1, userId);
            ins.setInt(2, ownerId);
            ins.setInt(3, ticketId);
            ins.executeUpdate();

            PreparedStatement updateCart = conn.prepareStatement("UPDATE Cart SET status='PURCHASED' WHERE ticket_id=? AND user_id=?");
            updateCart.setInt(1, ticketId);
            updateCart.setInt(2, userId);
            updateCart.executeUpdate();

            generateInvoice(request, ticketId, userId, ownerId, showTime);

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException(e);
        }

        request.setAttribute("ticketId", ticketId);
        request.setAttribute("status", "CONFIRMED");
        request.getRequestDispatcher("/Pursuc.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private String generateInvoice(HttpServletRequest request, int ticketId, int buyerId, int sellerId, Timestamp showTime)
            throws IOException {

        File baseDir = new File(request.getServletContext().getRealPath("/invoices"));
        if (!baseDir.exists()) baseDir.mkdirs();

        String invoiceId = UUID.randomUUID().toString();
        String invoiceName = "invoice_" + invoiceId + ".txt";
        request.setAttribute("invoiceId", invoiceId);
        File f = new File(baseDir, invoiceName);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO invoices(invoice_id, file_name, user_id, ticket_id) VALUES (?, ?, ?, ?)"
             )) {

            HttpSession s = request.getSession(false);
            int userId = (Integer) s.getAttribute("userid");

            ps.setString(1, invoiceId);
            ps.setString(2, invoiceName);
            ps.setInt(3, userId);
            ps.setInt(4, ticketId);

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        try (FileWriter w = new FileWriter(f)) {
            w.write("===== MOVIE TICKET INVOICE =====\n");
            w.write("Invoice ID  : " + invoiceId + "\n");
            w.write("Ticket ID   : " + ticketId + "\n");
            w.write("Buyer ID    : " + buyerId + "\n");
            w.write("Seller ID   : " + sellerId + "\n");
            w.write("Show Time   : " + showTime + "\n");
            w.write("Status      : CONFIRMED\n");
        }
        return invoiceId;
    }
}
*/


import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.sql.Timestamp;
import java.util.UUID;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.util.HashMap;
import java.util.Map;
import java.io.*;
import java.sql.*;
import java.util.UUID;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.UUID;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/BuyTicketServlet")
public class BuyTicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final long LOCK_TIME_MS = 10 * 60 * 1000;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendRedirect(request.getContextPath() + "/SignIn.jsp");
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

            PreparedStatement ps = conn.prepareStatement(
                "SELECT t.status, t.show_time, t.owner_id, " +
                "c.user_id AS cart_user, c.locked_at " +
                "FROM Tickets t " +
                "LEFT JOIN Cart c ON t.id=c.ticket_id AND c.status='PENDING' " +
                "WHERE t.id=? FOR UPDATE"
            );
            ps.setInt(1, ticketId);

            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                conn.rollback();
                response.sendError(404, "Ticket not found");
                return;
            }

            String status = rs.getString("status");
            Timestamp showTime = rs.getTimestamp("show_time");
            int sellerId = rs.getInt("owner_id");
            Integer cartUser = (Integer) rs.getObject("cart_user");
            Timestamp lockedAt = rs.getTimestamp("locked_at");

            long now = System.currentTimeMillis();

            if (!"available".equalsIgnoreCase(status)) {
                conn.rollback();
                response.sendError(409, "Ticket already purchased");
                return;
            }

            if (cartUser != null &&
                cartUser != userId &&
                lockedAt != null &&
                now - lockedAt.getTime() < LOCK_TIME_MS) {

                conn.rollback();
                response.sendError(409, "Ticket is in another user's cart!Try again after 10 min!");
                return;
            }
            
            if (showTime.before(new Timestamp(now))) {
                conn.rollback();
                response.sendError(400, "Show time passed");
                return;
            }

            PreparedStatement updateTicket = conn.prepareStatement(
                "UPDATE Tickets SET status='sold' WHERE id=?"
            );
            updateTicket.setInt(1, ticketId);
            updateTicket.executeUpdate();

            PreparedStatement clearCart = conn.prepareStatement(
                "DELETE FROM Cart WHERE ticket_id=?"
            );
            clearCart.setInt(1, ticketId);
            clearCart.executeUpdate();

            PreparedStatement insertSale = conn.prepareStatement(
                "INSERT INTO sellings(buyer_id, seller_id, ticket_id) VALUES (?, ?, ?)"
            );
            insertSale.setInt(1, userId);
            insertSale.setInt(2, sellerId);
            insertSale.setInt(3, ticketId);
            insertSale.executeUpdate();

            String invoiceId = generateInvoice(
                    request, ticketId, userId, sellerId, showTime
            );

            conn.commit();

            request.setAttribute("ticketId", ticketId);
            request.setAttribute("invoiceId", invoiceId);
            request.setAttribute("status", "CONFIRMED");
            request.getRequestDispatcher("/Pursuc.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ignored) {}
            response.sendError(500, "Purchase failed");
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException ignored) {}
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendError(405, "GET not allowed");
    }

    private String generateInvoice(HttpServletRequest request,
                                   int ticket, int buyer, int seller,
                                   Timestamp show)
            throws IOException, SQLException {

        File base = new File(
                request.getServletContext().getRealPath("/invoices")
        );
        if (!base.exists()) base.mkdirs();

        String invoiceId = UUID.randomUUID().toString();
        String fileName = "invoice_" + invoiceId + ".txt";
        File f = new File(base, fileName);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO invoices(invoice_id, file_name, user_id, ticket_id) " +
                 "VALUES (?, ?, ?, ?)"
             )) {
            ps.setString(1, invoiceId);
            ps.setString(2, fileName);
            ps.setInt(3, buyer);
            ps.setInt(4, ticket);
            ps.executeUpdate();
        }

        try (FileWriter w = new FileWriter(f)) {
            w.write("===== MOVIE TICKET INVOICE =====\n");
            w.write("Invoice ID : " + invoiceId + "\n");
            w.write("Ticket ID  : " + ticket + "\n");
            w.write("Buyer ID   : " + buyer + "\n");
            w.write("Seller ID  : " + seller + "\n");
            w.write("Show Time  : " + show + "\n");
            w.write("Status     : CONFIRMED\n");
        }

        return invoiceId;
    }
}
