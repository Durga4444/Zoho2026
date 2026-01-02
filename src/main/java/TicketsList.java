import java.io.IOException;
import model.encodeHTML;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.sql.Statement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Tickets;
//" ' or 1=1# "
//"' union select * from Tickets#"

/*@WebServlet("/TicketsList")
public class TicketsList extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Connection conn = DBConnection.getConnection();
        String location = request.getParameter("location");
       
      //  location = location.replaceAll("[^A-Za-z0-9 _.-]", "");
     /*if (!location.matches("^[a-zA-Z0-9_-]")) {
        response.sendError(400, "Invalid ");
        return;
        } *//*
        ArrayList<Tickets> arr = new ArrayList<>();

        if (conn != null && location != null) {
            try {
               PreparedStatement ps = conn.prepareStatement("SELECT * FROM Tickets WHERE address = ?");
               ps.setString(1, location);
               ResultSet rs = ps.executeQuery();
               
                //String sql = "SELECT * FROM Tickets WHERE address = '" + location + "'";
               // Statement st = conn.createStatement();
                //ResultSet rs = st.executeQuery(sql);

                while (rs.next()) {
                    Tickets t = new Tickets(
                            rs.getInt("id") + "",
                            rs.getString("movie_name"),
                            rs.getString("show_time"),
                            rs.getString("theatre_name"),
                            rs.getString("address"),
                            rs.getInt("price") + "",
                            rs.getString("status")
                    );
                    arr.add(t);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
     
        request.setAttribute("ticketsList", arr);
        request.setAttribute("searchLocation", location);
        response.setContentType("text/html");

        request.getRequestDispatcher("tickets1.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
*/
//'   or SUBSTRING((SELECT password FROM users WHERE email= 'bhuvana@gmail.com'), 1, 2) ='12';#

@WebServlet("/TicketsList")
public class TicketsList extends HttpServlet {
@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

    String location = request.getParameter("location");
    ArrayList<Tickets> tickets = new ArrayList<>();

    if (location != null && !location.isEmpty()) {

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {

            String sql = "SELECT * FROM Tickets WHERE address = '" + location + "'";
            boolean hasResult = st.execute(sql);

            if (hasResult) {
                try (ResultSet rs = st.getResultSet()) {
                    while (rs.next()) {
                        Tickets t = new Tickets(
                                rs.getInt("id") + "",
                                rs.getString("movie_name"),
                                rs.getString("show_time"),
                                rs.getString("theatre_name"),
                                rs.getString("address"),
                                rs.getInt("price") + "",
                                rs.getString("status")
                        );
                        tickets.add(t);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
            return;
        }
    }

    request.setAttribute("ticketsList", tickets);
    request.setAttribute("searchLocation", location);
    response.setContentType("text/html");
    request.getRequestDispatcher("tickets1.jsp").forward(request, response);
}
}

/*
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/TicketsList")
public class TicketsList extends HttpServlet {

    private static final List<String> ALLOWED_URLS = List.of(
        "http://localhost:8080/task2/Home.jsp",
        "https://www.whatsapp.com/",
        "https://localhost:8443/task/Home.jsp"
    );
    private static final List<String> DISALLOWED_PATHS = List.of(
        "/task/LogoutServlet"
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

       /* String targetUrl = request.getParameter("location");

        if (targetUrl == null || targetUrl.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing 'location'");
            return;
        }

        URL url = new URL(targetUrl);
        String path = url.getPath();

        if (DISALLOWED_PATHS.contains(path)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,"INVALID PATH");
            return;
        }
        
        if (!ALLOWED_URLS.contains(targetUrl)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "URL not allowed");
            return;
        }
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        try (InputStream in = conn.getInputStream()) {
            response.setContentType(conn.getContentType());
            in.transferTo(response.getOutputStream());
        }*/
    	/*
    	
    	
    	 String PROXY_ENDPOINT = "http://localhost:8080/task2/Dashboard";
    	 URL proxyUrl = new URL(PROXY_ENDPOINT);
         HttpURLConnection conn = (HttpURLConnection) proxyUrl.openConnection();

         
         
         String location = request.getParameter("location");
         try {
             conn.setRequestMethod("POST");
             conn.setDoOutput(true);
             conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
             String form = "location=" + URLEncoder.encode(location);
             
             try (OutputStream os = conn.getOutputStream()) {
                 os.write(form.getBytes());
             }
             int status = conn.getResponseCode();
             InputStream proxyIn = conn.getInputStream();
             if (proxyIn == null) {
                 response.setStatus(status);
                 return;
             }
             String contentType = conn.getContentType();
             if (contentType != null) response.setContentType(contentType);
             response.setStatus(status);
             InputStream inStream =  conn.getInputStream();
             response.setStatus(status);
             try ( OutputStream out = response.getOutputStream()) {
                 inStream.transferTo(out);
             }
            } finally {
                conn.disconnect();
            }
            
         /*HttpURLConnection conn = (HttpURLConnection) url.openConnection();
         conn.setRequestMethod("GET");
         try (InputStream in = conn.getInputStream()) {
             response.setContentType(conn.getContentType());
             in.transferTo(response.getOutputStream());
         }   
    }
}*/
