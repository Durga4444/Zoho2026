import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.CallableStatement;

//CREATE PROCEDURE getUser(IN uid INT)
//SELECT * FROM users WHERE id = uid;

//SET @sql = CONCAT('SELECT * FROM users WHERE name=', userInput);

/*DELIMITER //
  CREATE PROCEDURE AddUser(IN uname VARCHAR(50),IN uemail VARCHAR(50),IN uphone VARCHAR(15), IN upassword VARCHAR(15) )
   BEGIN
      INSERT INTO users (name, email, phone, password) VALUES (uname, uemail, uphone, upassword);
      SET hello = 'INSERT INTO users (name) VALUES (''' + uname + ''')';
	  PREPARE stmt FROM hello;
	  EXECUTE stmt;

   END //
    delimiter;
   
*/

//" ' or 1=1# "
//"' union select * from Tickets#"



// grant all privileges on mtickets.* to 'task'@'localhost'; 

@WebServlet("/SignUpServlet")
public class SignUpServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        CallableStatement cs = null;

        try {
            conn = DBConnection.getConnection();

            if (conn != null) {
                String name = request.getParameter("name");
                String email = request.getParameter("email");
                String phone = request.getParameter("phoneno");
                String pw = request.getParameter("pw");
    			
    			
    			/*PreparedStatement ps = conn.prepareStatement("insert into users(name,email,phone,password) values(?,?,?,?)");
				ps.setString(1, name);
				ps.setString(2, email);
				ps.setString(3,phone);
				ps.setString(4, pw);
			    int rows = ps.executeUpdate();
				
			    if(rows>0) 
			        out.println("<h1>User Added Successfully!<h1>"); 
			    */
                
                /* 
                 Statement stmt = conn.createStatement();
				String query =
				    "INSERT INTO users(name,email,phone,password) VALUES ('"
				    + name + "','"
				    + email + "','"
				    + phone + "','"
				    + pw + "')";
				
				int rows = stmt.executeUpdate(query);
				
				if (rows > 0)
				    out.println("<h1>User Added Successfully!</h1>");
				*/

                cs = conn.prepareCall("{CALL AddUser(?, ?, ?, ?)}");
                cs.setString(1, name);
                cs.setString(2, email);
                cs.setString(3, phone);
                cs.setString(4, pw);

                int rows = cs.executeUpdate();

                if (rows > 0)
                    out.println("<h1>User Added Successfully!</h1>");
                else
                    out.println("<h3>Insertion Failed!</h3>");
            } else {
                out.println("<h1>DB Connection Failed</h1>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        } finally {
            try {
                if (cs != null) cs.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
