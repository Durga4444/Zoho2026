import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter("/*")
public class Payload implements Filter {

    private static final int MAX_SIZE = 1024 * 1024; 
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        int size = request.getContentLength();

        if (size > MAX_SIZE) {
            response.setStatus(413); 
            response.getWriter().write("Request body too large");
            return;
        }

        chain.doFilter(req, res);
    }
}
/*for (String[] values : request.getParameterMap().values()) {
    for (String v : values) {
        if (v != null && v.length() > 200) {
            response.sendError(400, "Parameter too long");
            return;
        }
    }
}
*/
