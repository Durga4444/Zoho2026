import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/SignInServlet")
public class SignInServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String SECRET_KEY = "6LcKQDYsAAAAAOuz8OAPkU_ooYzBoRHZKyRonMs2";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
     

        String email   = request.getParameter("email");
        String pw      = request.getParameter("pw");
        //String captcha = request.getParameter("g-recaptcha-response");

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                response.sendError(500, "DB connection failed");
                return;
            }

           
        /*   if (!verifyCaptcha(captcha)) {
                response.getWriter().println("Captcha verification failed");
                return;
            }
            */
            
            Statement stmt = conn.createStatement();

            String query =
                "SELECT id, name, role, password FROM users " +
                "WHERE email = '" + email + "' AND (password = '" + pw + "')"; 
            
            System.out.println("que"+query);
       
            ResultSet rs = stmt.executeQuery(query);
           System.out.println("ihlk");
            if (!rs.next()) {
                response.getWriter().println("Invalid Email or Password");
                return;
            }

            if (!rs.isLast()) {
                response.getWriter().println("Invalid Email or Password");
                return;
            }
            int userId = rs.getInt("id");
            String name = rs.getString("name");
            String role = rs.getString("role");

            HttpSession session = request.getSession(true);
            session.setAttribute("userid", userId);
            session.setAttribute("name", name);
            session.setAttribute("role", role);

            response.getWriter().println(role);

            rs.close();
            stmt.close();

        } 

            /*ResultSet rs = stmt.executeQuery(query);

            String sql = "SELECT id, name, role FROM users WHERE email = ? AND password = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, email);
                ps.setString(2, pw);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int userId   = rs.getInt("id");
                        String name  = encodeHTML.encodeHTML(rs.getString("name"));
                        String role  = rs.getString("role");

                        HttpSession session = request.getSession(true);
                        session.setAttribute("userid", userId);
                        session.setAttribute("name", name);
                        session.setAttribute("role", role);

                        response.getWriter().println(role);

                    } else {
                        response.getWriter().println("Invalid Email or Password");
                    }
                }
            }

        } */catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Server error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.sendError(405, "GET not allowed");
    }

    
        private boolean verifyCaptcha(String token) throws IOException {

            if (token == null || token.isEmpty()) {
                return false;
            }

            URL url = new URL("https://www.google.com/recaptcha/api/siteverify");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("POST");
            con.setConnectTimeout(5000);
            con.setReadTimeout(5000);
            con.setDoOutput(true);

            con.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded"
            );

            String params =
                "secret=" + URLEncoder.encode(SECRET_KEY, "UTF-8") +
                "&response=" + URLEncoder.encode(token, "UTF-8");

           try (OutputStream os = con.getOutputStream()) {
                os.write(params.getBytes());
                os.flush();
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }

            System.out.println("CAPTCHA RAW RESPONSE = " + sb);

            return sb.toString().contains("\"success\": true");
        }
}
//' OR SUBSTRING(password,1,2)='12');#
//' OR IF(1=1, BENCHMARK(20000000, POW(12345,12345), 0)) ;#

//' OR IF(1=2, SLEEP(10), 0)) ;#