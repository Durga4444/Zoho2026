
import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


public class Header implements Filter {

	String nonce = UUID.randomUUID().toString();
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletResponse res = (HttpServletResponse) response;
		HttpServletRequest req = (HttpServletRequest) request;

		req.setAttribute("nonce",nonce);
		// res.setHeader("Content-Security-Policy","default-src 'self'; style-src 'self' 'unsafe-inline'");
		res.setHeader("X-Content-Type-Options", "nosniff");
		res.setHeader("Content-Security-Policy","style-src 'self' 'unsafe-inline'");
		// res.setHeader("Content-Security-Policy","script-src 'self' 'nonce-" + nonce+"'");
		res.setHeader("Strict-Transport-Security", "max-age=63072000;  preload");

		chain.doFilter(request, response);

	}


}
