import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginFil implements Filter {

    private static final int MAX_ATTEMPTS = 2;            
    private static final long LOCK_TIME_MS = 1 * 60000;  
    private final Map<String, Integer> attemptMap = new HashMap<>();
    private final Map<String, Long> lockMap = new HashMap<>();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String username = request.getParameter("username");
        if (username == null) {
            chain.doFilter(req, res);
            return;
        }

        long now = System.currentTimeMillis();

        if (lockMap.containsKey(username)) {
            long lockStart = lockMap.get(username);
            if (now - lockStart < LOCK_TIME_MS) {
                response.setStatus(429);
                response.getWriter().write("Account locked. Try again later.");
                return;
            } else {
                lockMap.remove(username);
                attemptMap.remove(username);
            }
        }

        chain.doFilter(req, res);

        Boolean loginFailed = (Boolean) request.getAttribute("LOGIN_FAILED");
        if (loginFailed != null && loginFailed) {
           
            int attempts = attemptMap.getOrDefault(username, 0) + 1;
            attemptMap.put(username, attempts);

            if (attempts >= MAX_ATTEMPTS) {
                lockMap.put(username, now);
                response.setStatus(429);
                response.getWriter().write("Too many failed attempts. Account locked for 15 minutes.");
            }
        } else {
         
            attemptMap.remove(username);
            lockMap.remove(username);
        }
    }
}
