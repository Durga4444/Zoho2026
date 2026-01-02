import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

public class Monitor implements Filter {

    private static final AtomicInteger activeRequests = new AtomicInteger(0);

    private static final int MAX_ACTIVE = 200; 
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        int current = activeRequests.incrementAndGet();

        if (current > MAX_ACTIVE) {
            ((HttpServletResponse) res).sendError(429, "Too Many Requests");
            activeRequests.decrementAndGet();
            return;
        }

        try {
            chain.doFilter(req, res);
        } finally {
            activeRequests.decrementAndGet();
        }
    }
}
