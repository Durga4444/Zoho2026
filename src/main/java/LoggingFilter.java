import java.io.IOException;
import java.util.Date;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;


public class LoggingFilter implements Filter {
	 
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;


        HttpSession session = req.getSession(false);

        String username = "Anonymous"; 
        if (session != null && session.getAttribute("name") != null) {
            username = (String) session.getAttribute("name");
        }

        System.out.println("User '" + username + "' accessed: "  + req.getRequestURI() + " at " + new java.util.Date());

        System.out.println("Logging filter start");       
        chain.doFilter(request, response);
        System.out.println("Logging filter end");
    }


  
}
