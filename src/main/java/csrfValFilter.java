import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;

public class csrfValFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String url = request.getRequestURI();
        
        
       if(url.equals("/task/SignInServlet") || url.endsWith(".jsp"))
       {
    	   
          chain.doFilter(req, res);
    	  return ;
       }
       
        String method = request.getMethod();
        if("POST".equalsIgnoreCase(method)) {
            String sessionToken = (String) request.getSession().getAttribute("csrfToken");
        	
        	/*String csrfToken = null;
        	 Cookie[] cookies = request.getCookies();
             if (cookies != null) {
                 for (Cookie cookie : cookies) {
                     if ("CSRF-TOKEN".equals(cookie.getName())) 
                         csrfToken = cookie.getValue();
                     }}*/
                
         String submittedToken = request.getParameter("csrfToken");
         //   String  submittedToken = request.getHeader("X-CSRF-TOKEN");
          
         if (sessionToken == null || submittedToken == null || !sessionToken.equals(submittedToken)) {
        //  if (csrfToken == null || submittedToken == null || !csrfToken.equals(submittedToken)) {
        	//	if(csrfToken == null) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
                return;
            }
       } chain.doFilter(req, res);
    }}

/*
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class csrfValFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String url = request.getRequestURI();

        if (url.equals("/task/SignInServlet") || url.endsWith(".jsp")) {
            chain.doFilter(req, res);
            return;
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {

            String submittedToken = request.getParameter("csrfToken");
  
            if (submittedToken == null) {
                response.sendError(403, "Missing CSRF token");
                return;
            }
            String[] parts = submittedToken.split(":");
           
            String random = parts[0];
            String receivedSignature = parts[1];

            String expectedSignature = CsrfUtil.sign(random + request.getSession().getId());

            if (!expectedSignature.equals(receivedSignature)) {
                response.sendError(403, "Invalid CSRF token");
                return;
            }
        }

        chain.doFilter(req, res);
    }
}
*/

