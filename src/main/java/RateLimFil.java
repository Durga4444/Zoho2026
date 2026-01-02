/*import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
public class RateLimFil implements Filter {

    private static final int MAX_REQ = 30;      
    private static final long  time= 60000; 
    private final Map<String, Integer> countMap = new HashMap<>();
    private final Map<String, Long> timeMap = new HashMap<>();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String ip = request.getRemoteAddr();
        long now = System.currentTimeMillis();

        int count = countMap.getOrDefault(ip, 0);
        long start = timeMap.getOrDefault(ip, now);
        if (now - start > time) {
            start = now;
            count = 0;
        }

        count++;

        if (count > MAX_REQ) {
            response.setStatus(429);
            response.getWriter().write("Too many requests. Try again later.");
            return;
        }

        countMap.put(ip, count);
        timeMap.put(ip, start);

        chain.doFilter(req, res);
    }
}*/


import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter("/*")
public class RateLimFil implements Filter {

    private static final int MAX_REQ = 20;           
    private static final long TIME = 60000;   
    private final Map<String, Integer> countMap = new HashMap<>();
    private final Map<String, Long> timeMap = new HashMap<>();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String sessionID = null;
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("anon_session".equals(c.getName())) {
                    sessionID = c.getValue();
                    break;
                }
            }
        }
        if (sessionID == null) {
            sessionID = UUID.randomUUID().toString();
            Cookie cookie = new Cookie("anon_session", sessionID);
            cookie.setMaxAge(5 * 60); 
            cookie.setHttpOnly(true);
            cookie.setPath("/"); 
            response.addCookie(cookie);
        }

        long now = System.currentTimeMillis();
        int count = countMap.getOrDefault(sessionID, 0);
        long start = timeMap.getOrDefault(sessionID, now);

        if (now - start > TIME) {
            start = now;
            count = 0;
        }

        count++;

        if (count > MAX_REQ) {
            response.setStatus(429);
            response.getWriter().write("Too many requests. Try again later.");
            return;
        }

        countMap.put(sessionID, count);
        timeMap.put(sessionID, start);

        chain.doFilter(req, res);
    }
}

