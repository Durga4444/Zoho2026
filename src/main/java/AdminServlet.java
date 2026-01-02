

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/AdminServlet")
public class AdminServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	
	     HttpSession se = request.getSession();
		
		int id = Integer.parseInt(request.getParameter("userId"));
		Connection conn = DBConnection.getConnection();
		PrintWriter out= response.getWriter();
		if(conn!=null)
		{
			
			try {
				conn.setAutoCommit(true);

				PreparedStatement ps = conn.prepareStatement("delete from Users where id = ?");
				ps.setInt(1, id);
				
				int rows = ps.executeUpdate();
				if(rows>0)out.println("<h1>User Removed</h1>");
				else out.println("<h1>User Not Found</h1>");
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
		}
		else {
			out.println("DB Connection failed");
		}
		
	
	
	
	}
}
