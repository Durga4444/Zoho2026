import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession(false);
        if (session != null) {
        	String msg = request.getParameter("msg");
        	out.println("<h1>Logged Out</h1>"+msg);
            session.invalidate();
        }
        else
        	out.println("Logout Errror");
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doGet(req, resp);
    }
}
/*
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        URL url = new URL("http://localhost:8080/task2/TicketsList?user=JohnDoe&action=logout");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        response.setContentType("text/html");
        try (InputStream in = conn.getInputStream();
            var out = response.getOutputStream()) {
            out.write(("<h3>Response from TicketsList (Status " 
                       + conn.getResponseCode() + "):</h3><hr>").getBytes());
            in.transferTo(out);
        }
    }
} */

/*
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.util.List;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    private static final List<String> ALLOWED_HOSTS = List.of(
            "www.whatsapp.com"
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

   
        String targetUrl = request.getParameter("url");

        if (targetUrl == null || targetUrl.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "URL is required");
            return;
        }

        URL url = new URL(targetUrl);

        if (!isValid(url)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "URL not allowed");
            return;
        }

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty(
                "Content-Type", "application/x-www-form-urlencoded"
        );

        String postData = "user=JohnDoe&action=logout";

        try (OutputStream os = conn.getOutputStream()) {
            os.write(postData.getBytes());
        }

        response.setContentType("text/plain");
        try (InputStream in = conn.getInputStream();
             OutputStream out = response.getOutputStream()) {
            in.transferTo(out);
        }

        conn.disconnect();
    }

      private boolean isValid(URL url) {

        if (!"https".equalsIgnoreCase(url.getProtocol())) {
            return false;
        }

        if (!ALLOWED_HOSTS.contains(url.getHost())) {
            return false;
        }

       /* try {
            InetAddress ip = InetAddress.getByName(url.getHost());

            if (ip.isAnyLocalAddress()      
                    || ip.isLoopbackAddress()
                    || ip.isSiteLocalAddress()
            ) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }*/

/*
        return true;
    }
}*/
