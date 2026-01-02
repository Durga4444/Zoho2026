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

@WebFilter({"/AllTicketsServlet","/AllAvailUsers"}) 
public class BroAcc implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        
        HttpSession s = request.getSession(false);
        if(s == null || !s.getAttribute("role").equals("admin")) 
        {
        	   response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not Authenticated");
        	   return;
        }
        
       
        
        chain.doFilter(request, response);
    }
}
