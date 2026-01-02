/*import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/UploadTicketsServlet")
public class UploadTicketsServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	    public static String sanitize(String input) {
	        if (input == null) return null;
	        input = input.replaceAll("(?i)<script>.*</script>", "");
	        return input;
	    }
	
	public static boolean isValidName(String s) {
	        if (s == null || s.isEmpty()) return false;
	        return s.matches("[A-Za-z0-9 .'-]{1,100}");  }
	  
	public static boolean isValidAName(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.matches("[A-Za-z0-9 .'-,/]{1,100}");  }

	    
	
	    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	   Connection conn = DBConnection.getConnection();
	    PrintWriter out = response.getWriter();
	   if(conn!=null)
	   {
		   try {
		   String mname = request.getParameter("mname");
		   String tname = request.getParameter("tname");
		   String times = request.getParameter("time");
		   Timestamp time = Timestamp.valueOf(times.replace("T", " ") + ":00");
		   String  pric =request.getParameter("price");
		   String add = request.getParameter("add");
		   for (String[] values : request.getParameterMap().values()) {
		    for (String v : values) {
		        if (v != null && v.length() > 200) {
		            response.sendError(400, "Parameter too long");
		            return;
		        }
		    }
		}

		 /*  if (!isValidName(mname)) {
			    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid movie name");
			    return;
			}
		   if (!isValidName(mname)) {
			    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid theatre name");
			    return;
			}

		   if (!isValidAName(add)) {
			    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Address");
			    return;
			}

		   if (!isValidPrice(pric)) {
			    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid movie name");
			    return;
			}
		   

*/
	

/*
          int price = Integer.parseInt(pric);
		   
		   
		   sanitize(mname);
		   sanitize(tname);
		   sanitize(add);
		   
		   
		   HttpSession se = request.getSession(false); 
		   if (se == null || se.getAttribute("userid") == null) {
		       response.sendRedirect("signin.jsp");
		       return;
		   }
		   int userid = (Integer) se.getAttribute("userid");

		   PreparedStatement ps = conn.prepareStatement("insert into Tickets (movie_name,theatre_name,show_time,price,address,owner_id) values(?,?,?,?,?,?)");
		   ps.setString(1,mname);
		   ps.setString(2, tname);
		   ps.setTimestamp(3,time);
		   ps.setInt(4,price);
		   ps.setString(5,add);
		   ps.setInt(6, userid);
		   int nr = ps.executeUpdate();
		   if(nr>0)
			   out.println("<h1>Ticket Added</h1>");
		   else
			   out.println("<h1>Error in Adding Ticket</h1>");
		   }
		   catch(Exception e)
		   {
			   e.printStackTrace();
		   }
	   }
	   else
		out.println("DB connection failed");   
	}
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		doGet(request, response);
	}

}*/


import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

@WebServlet("/UploadTicketsServlet")
public class UploadTicketsServlet extends HttpServlet {

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
	        throws ServletException, IOException {

	    response.setContentType("text/plain");
	    PrintWriter out = response.getWriter();

	    BufferedReader reader = request.getReader();
	    StringBuilder xml = new StringBuilder();
	    String line;
	    
	    String xmlString = xml.toString();

	 /*  if (xmlString.contains("<!DOCTYPE") || xmlString.contains("&")) {
	     out.println("ERROR: Malicious XML detected!");
	     return;
	 }*/

	 
	    while ((line = reader.readLine()) != null) {
	        xml.append(line);
	    }

	    System.out.println("XML RECEIVED:\n" + xml);

	    try {
	        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
	      //dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);
           //dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
            //dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setXIncludeAware(true);
            dbf.setNamespaceAware(true);
           //dbf.setExpandEntityReferences(false);
          
	        DocumentBuilder db = dbf.newDocumentBuilder();
	      /*  db.setEntityResolver((publicId, systemId) -> {
                System.out.println("Blocked external entity: " + systemId);
                return new InputSource(new StringReader(""));
            });*/
	        Document doc = db.parse(new InputSource(new StringReader(xml.toString())));

	        String mname = doc.getElementsByTagName("mname").item(0).getTextContent();
	        String tname = doc.getElementsByTagName("tname").item(0).getTextContent();
	        String timeStr = doc.getElementsByTagName("time").item(0).getTextContent();
	        String priceStr = doc.getElementsByTagName("price").item(0).getTextContent();
	        String address = doc.getElementsByTagName("add").item(0).getTextContent();

	        int price = 0;

	        if (priceStr != null && !priceStr.isEmpty() && priceStr.matches("\\d+")) {
	            price = Integer.parseInt(priceStr);
	        }
            
	        Timestamp time = Timestamp.valueOf(timeStr.replace("T", " ") + ":00");

	        Connection conn = DBConnection.getConnection();
	        PreparedStatement ps = conn.prepareStatement(
	            "INSERT INTO Tickets (movie_name, theatre_name, show_time, price, address, owner_id) " +
	            "VALUES (?, ?, ?, ?, ?, ?)"
	        );
	        ps.setQueryTimeout(5);
	        ps.setString(1, mname);
	        ps.setString(2, tname);
	        ps.setTimestamp(3, time);
	        ps.setInt(4, price); 
	        ps.setString(5, address);
	        ps.setInt(6, 17); 
	        ps.executeUpdate();
	     
	        out.println("Ticket Added Successfully");
	        out.println("Movie Name: " + mname);

	    } catch (Exception e) {
	        e.printStackTrace();
	        out.println("ERROR: " + e.toString());
	    }
	}
}