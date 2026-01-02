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
import model.*;
@WebServlet("/AllAvailUsers")
public class AllAvailUsers extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Connection conn = DBConnection.getConnection();
        PrintWriter out = response.getWriter();

        if (conn != null) {
            ArrayList<AllUsers> allusers = new ArrayList<>();
            try {
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM users");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    AllUsers t = new AllUsers(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("role")
                    );
                    allusers.add(t);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            request.setAttribute("LisUsers", allusers);

            request.getRequestDispatcher("AdminDB.jsp").forward(request, response);
        } else {
            out.println("DB Connection Failed!");
        }
    }
}
