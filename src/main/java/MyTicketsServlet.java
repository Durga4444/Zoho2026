import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Tickets;
@WebServlet("/MyTicketsServlet")
public class MyTicketsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendRedirect("SignIn.jsp");
            return;
        }

        int userid = (Integer) session.getAttribute("userid");
        ArrayList<Tickets> ticketsList = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps =
                 conn.prepareStatement("SELECT * FROM Tickets")) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Tickets t = new Tickets(
                        Integer.toString(rs.getInt("id")),
                        rs.getString("movie_name"),
                        rs.getString("show_time"),
                        rs.getString("theatre_name"),
                        rs.getString("address"),
                        Integer.toString(rs.getInt("price")),
                        rs.getString("status")
                );
                ticketsList.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500);
            return;
        }

        response.setContentType("text/html");
        request.setAttribute("ticketsList2", ticketsList);
        request.getRequestDispatcher("tickets.jsp").forward(request, response);
    }
}
