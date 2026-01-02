import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;

/*
public class csrfFilter implements Filter {

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		String url = request.getRequestURI();
		
	/*	HttpSession se = request.getSession();
        String csrfToken = (String)se.getAttribute("csrfToken");
        if(csrfToken == null) {
        	  csrfToken = UUID.randomUUID().toString();
        	  se.setAttribute("csrfToken",csrfToken);
        }
		 */


		/*String csrfToken = null;
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie c : cookies) {
				if ("CSRF-TOKEN".equals(c.getName())) {
					csrfToken = c.getValue();
					break;                                          
				}
			}
			if (csrfToken == null) {
				csrfToken = UUID.randomUUID().toString();
				Cookie csrfCookie = new Cookie("CSRF-TOKEN", csrfToken);     
				csrfCookie.setAttribute("SameSite", "Strict"); 

				//SameSite is a browser-side security attribute that controls whether cookies are included in cross-site HTTP requests.

				response.addCookie(csrfCookie);
			}     
		}*/
		

		/*chain.doFilter(request, response);
	}
}*/


import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;

public class csrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        
        boolean found = false;
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("CSRF-TOKEN".equals(c.getName())) {
                    found = true;
                    break;
                }
            }
        }

        if (!found) {
            String random = UUID.randomUUID().toString();
            String sessionId = request.getSession().getId();
            String signature = CsrfUtil.sign(random + sessionId);
            String csrfToken = random + ":" + signature;
            
            Cookie cookie = new Cookie("CSRF-TOKEN", csrfToken);
            cookie.setPath("/");
            cookie.setHttpOnly(false); 
            cookie.setSecure(true);
            cookie.setAttribute("SameSite", "Strict");

            response.addCookie(cookie);
        }

        chain.doFilter(request, response);
    }
}


