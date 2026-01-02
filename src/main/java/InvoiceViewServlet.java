  /*  response.setContentType("application/octet-stream"); 
        response.setHeader("Content-Disposition", "attachment; filename=\"" + f.getName() + "\"");
        response.setHeader("Content-Length", String.valueOf(f.length())); 
        // response.setHeader("Content-Length", "102400");

        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(f));
             OutputStream os = response.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
                os.flush();
            }
        }      */  
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptEngineManager;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
//echo "THIS IS OUTSIDE WEBAPP" > secret.txt

//https://localhost:8443/task/ViewInvoice?file=../../secret.txt
//cd /home/eshwari-nts0191/eclipse-workspace/.metadata/.plugins/org.eclipse.wst.server.core/tmp0/wtpwebapps/
/*     try {
        request.getRequestDispatcher(file).forward(request, response);	
		} catch (ServletException e) {
		e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}*/

//exec(open(request.args['file']).read())

@WebServlet("/ViewInvoice")
public class InvoiceViewServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession s = request.getSession(false);
        if (s == null || s.getAttribute("userid") == null) {
            response.sendRedirect(request.getContextPath() + "/SignIn.jsp");
            return;
        }
        String file = request.getParameter("file");
     
        File baseDir = new File(getServletContext().getRealPath("/invoices"));
        File f = new File(baseDir, file);
     /*   if (file == null || !file.matches("^invoice_[0-9]+\\.txt$")) {
            response.sendError(400, "Invalid invoice");
            return;
        }

        if (!f.getCanonicalPath().startsWith(baseDir.getCanonicalPath())) {
            response.sendError(403, "Forbidden");
            return;
        }

        if (!f.exists()) {
            response.sendError(404, "File not found");
            return;
        }*/

       //response.setContentType("text/plain");
       // String f = toString(file);
     try {
      	 //request.getRequestDispatcher("/invoices/" + file).forward(request, response);
         request.getRequestDispatcher(file).forward(request, response);
       
		} //catch (ServletException e) {
		//e.printStackTrace();}
     catch (Exception e) {
			e.printStackTrace();
		}}}
    
// IDOR 
/*@WebServlet("/ViewInvoice")
public class InvoiceViewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userid") == null) {
            response.sendRedirect(request.getContextPath() + "/SignIn.jsp");
            return;
        }

        int userId = (int) session.getAttribute("userid");
        String invoiceId = request.getParameter("invoiceId");
         System.out.println("INID" + invoiceId);
         System.out.println("userid" +  userId);
        boolean ownsInvoice = InvoiceDAO.userOwnsInvoice(userId, invoiceId);
        if (!ownsInvoice) {
            response.sendError(403, "Access denied");
            return;
        }
        
        String fileName = "invoice_" + invoiceId + ".txt";
        File baseDir = new File(getServletContext().getRealPath("/invoices"));
        File file = new File(baseDir, fileName);

        if (!file.exists()) {
            response.sendError(404, "Invoice not found");
            return;
        }

        response.setContentType("text/plain");
        try (BufferedReader br = new BufferedReader(new FileReader(file));
            PrintWriter out = response.getWriter()) {
            String line;
            while ((line = br.readLine()) != null) {
                out.println(line);
            }
        }
    }
}
*/

/*

import java.io.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/ViewInvoice")
public class InvoiceViewServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession s = request.getSession(false);
        if (s == null || s.getAttribute("userid") == null) {
            response.sendRedirect(request.getContextPath() + "/SignIn.jsp");
            return;
        }

        String file = request.getParameter("file");

        File baseDir = new File(getServletContext().getRealPath("/invoices"));
        File f = new File(baseDir, file);

        /*
        if (file == null || !file.matches("^invoice_[0-9]+\\.txt$")) {
            response.sendError(400, "Invalid invoice");
            return;
        }

        if (!f.getCanonicalPath().startsWith(baseDir.getCanonicalPath())) {
            response.sendError(403, "Forbidden");
            return;
        }

        if (!f.exists()) {
            response.sendError(404, "File not found");
            return;
        }
       
     if (!f.exists() || !f.isFile()) {
            response.sendError(404, "File not found");
            return;
        }

    
        try (BufferedReader br = new BufferedReader(new FileReader(f));
             PrintWriter out = response.getWriter()) {
            String line;
            while ((line = br.readLine()) != null) {
                out.println(line);
            }
        }
            }
}*/