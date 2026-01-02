import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter("/*")
public class WAFFil implements Filter {

    private static final String[] MALICIOUS_STRINGS = new String[]{
        "<script",
        "onerror",
        "onload",
        "javascript:",
        "' or 1=1",
        "union select",
        "select *",
        "drop table",
        "insert into",
        "delete from",
        "--",
        ";--",
        "sleep",
        "../",
        "%2e%2e"
    };

    private static final Set<String> SAFE_PARAMS = Set.of("g-recaptcha-response");

    private static final Set<String> BLOCKED_IPS = Set.of(
        "127.0.0.2",
        "192.168.1.100"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String clientIp = request.getRemoteAddr();

        if (BLOCKED_IPS.contains(clientIp)) {
            block(response, "Blocked IP: " + clientIp);
            return;
        }

        if (isMalicious(request.getRequestURI())) {
            block(response, "Malicious URL detected");
            return;
        }

        for (String paramName : request.getParameterMap().keySet()) {
            if (SAFE_PARAMS.contains(paramName)) continue;
            String value = request.getParameter(paramName);
            if (isMalicious(value)) {
                block(response, "Malicious parameter: " + paramName);
                return;
            }
        }
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String body = sb.toString();
        System.out.println("WAF bo"+sb);
        
        
        if (isMalicious(body)) {
            block(response, "Malicious content in body");
            return;
        }


        String cookie = request.getHeader("Cookie");
        if (isMalicious(cookie)) {
            block(response, "Malicious header: Cookie");
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean isMalicious(String input) {
        if (input == null) return false;

        String decoded = URLDecoder.decode(input, StandardCharsets.UTF_8).toLowerCase();
        for (String bad : MALICIOUS_STRINGS) {
            if (decoded.contains(bad)) {
                return true;
            }
        }
        return false;
    }

    private void block(HttpServletResponse response, String reason) throws IOException {
        System.out.println("WAF BLOCKED: " + reason);
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.getWriter().write("Blocked by WAF: " + reason);
    }
}
