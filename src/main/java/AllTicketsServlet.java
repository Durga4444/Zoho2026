import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Tickets;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import model.*;
@WebServlet("/AllTicketsServlet")
public class AllTicketsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Connection conn = DBConnection.getConnection();
        PrintWriter out = response.getWriter();

        if (conn != null) {
            ArrayList<Tickets> ticketList = new ArrayList<>();
            try {
                PreparedStatement ps = conn.prepareStatement("select * from Tickets");
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    Tickets t = new Tickets(
                        model.encodeHTML.encodeHTML(Integer.toString(rs.getInt("id"))),
                        model.encodeHTML.encodeHTML(rs.getString("movie_name")),
                        model.encodeHTML.encodeHTML(rs.getString("show_time")),
                        model.encodeHTML.encodeHTML(rs.getString("theatre_name")),
                        model.encodeHTML.encodeHTML(rs.getString("address")),
                        model.encodeHTML.encodeHTML(Integer.toString(rs.getInt("price"))),
                        model.encodeHTML.encodeHTML(rs.getString("status"))
                    );
                    ticketList.add(t);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            request.setAttribute("ticketList", ticketList);
            request.getRequestDispatcher("AdminDB.jsp").forward(request, response);
        } else {
            out.println("DB Connection Failed!");
        }
    }
}
