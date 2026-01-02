import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*") 
public class DefaultDeny implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        String uri = request.getRequestURI();
        System.out.println("URI" + uri);
        if (uri.endsWith("SignIn.jsp") || uri.endsWith("SignInServlet")) {
            chain.doFilter(req, res);
            return;
        }

        if (role == null) {
            response.sendRedirect("SignIn.jsp");
            return;
        }

        if (uri.startsWith(request.getContextPath() + "/AdminDB") && !"admin".equals(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        
        chain.doFilter(req, res);
    }
}
