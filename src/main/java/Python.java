import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/Python")
public class Python extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain");

        String file = getServletContext().getRealPath("/python/test.py");

        ProcessBuilder pb = new ProcessBuilder("python3", file);
        pb.redirectErrorStream(true);

        try {
            Process process = pb.start();
            try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));
                 PrintWriter out = response.getWriter()) {

                String line;
                while ((line = br.readLine()) != null) {
                    out.println(line);
                }
            }
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}