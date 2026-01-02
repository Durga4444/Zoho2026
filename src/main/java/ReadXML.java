import java.io.IOException;
import java.io.PrintWriter;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
//	doc.normalizeDocument();

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@WebServlet("/ReadXML")
public class ReadXML extends HttpServlet {

	private void printNodes(Node node, PrintWriter out) {

		if (node.getNodeType() == Node.ELEMENT_NODE) {
			out.println("<" + node.getNodeName() + ">");
		}

		NodeList children = node.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node child = children.item(i);
			if (child.getNodeType() == Node.ELEMENT_NODE) {
				printNodes(child, out);
			} 
			else if (child.getNodeType() == Node.TEXT_NODE) {
				String text = child.getTextContent().trim();
				if (!text.isEmpty()) {
					out.println(text);
				}
			}
		}
		if (node.getNodeType() == Node.ELEMENT_NODE) {
			out.println("</" + node.getNodeName() + ">");
		}
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/plain");
		PrintWriter out = response.getWriter();

		try {
			String xmlPath = getServletContext().getRealPath("/WEB-INF/input.xml");     
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			//factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			//factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
			//factory.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
			//factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

			//factory.setXIncludeAware(true);
			//factory.setNamespaceAware(true);

			//factory.setExpandEntityReferences(false);
		   // factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(xmlPath);
		
			out.println("Root element: " + doc.getDocumentElement().getNodeName());
			out.println();

			printNodes(doc.getDocumentElement(), out);

		} catch (Exception e) {
			out.println("Error while parsing XML:");
			e.printStackTrace(out);
		}
	}
} 

/*
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;

import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ReadXML")
public class ReadXML extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {
            String xmlPath = getServletContext().getRealPath("/WEB-INF/input.xml");
            File xmlFile = new File(xmlPath);

            SAXParserFactory factory = SAXParserFactory.newInstance();

            //factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
           //factory.setFeature("http://xml.org/sax/features/external-general-entities", false);

           // factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setXIncludeAware(false);

            SAXParser parser = factory.newSAXParser();

            parser.parse(new FileInputStream(xmlFile), new DefaultHandler() {


                @Override
                public void startElement(String uri, String localName, String qName, Attributes attributes) {

                	out.println("<" + qName + ">");
                }

                @Override
                public void characters(char[] ch, int start, int length) {
                    String text = new String(ch, start, length).trim();
                    out.println(text);
                }

                @Override
                public void endElement(String uri, String localName, String qName) {
                    out.println("</" + qName + ">");
                }
            });

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}*/
/*

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;

import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ReadXML")
public class ReadXML extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        try {
            String xmlPath = getServletContext().getRealPath("/WEB-INF/input.xml");
            File xmlFile = new File(xmlPath);

            XMLInputFactory factory = XMLInputFactory.newInstance();

        // factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
          //  factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);


            XMLStreamReader reader =
                    factory.createXMLStreamReader(new FileInputStream(xmlFile));

            while (reader.hasNext()) {

                int event = reader.next();
              //  System.out.println(event+ "e");
               // System.out.println(reader +"r");
                if (event == XMLStreamConstants.START_ELEMENT) {
                    out.println("<" + reader.getLocalName() + ">");
                }
                else if (event == XMLStreamConstants.CHARACTERS) {
                    String text = reader.getText().trim();
                     out.println(text);
                }
                else if (event == XMLStreamConstants.END_ELEMENT) {
                    out.println("</" + reader.getLocalName() + ">");
                }
            }

            reader.close();

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}*/
/*

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/ReadXML")
public class ReadXML extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();   

        try {
            String xmlFile = getServletContext().getRealPath("/WEB-INF/input.xml");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setXIncludeAware(false); 
            factory.setExpandEntityReferences(false); 
            DocumentBuilder builder = factory.newDocumentBuilder();


            Document doc = builder.parse(xmlFile);
            String user = doc.getElementsByTagName("emp").item(1).getTextContent();

            Connection conn = DBConnection.getConnection();
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE name = ?");
                ps.setString(1, user);
                ps.executeUpdate();
            } catch(Exception e){
                e.printStackTrace();
            }

            printNodes(doc.getDocumentElement(), out);

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }

    private void printNodes(Node node, PrintWriter out) {

        if (node.getNodeType() == Node.ELEMENT_NODE) {
            out.println("<" + node.getNodeName() + ">");
        }

        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node c = children.item(i);
            if (c.getNodeType() == Node.ELEMENT_NODE) {
                printNodes(c, out);
            } else if (c.getNodeType() == Node.TEXT_NODE) {
                String text = c.getTextContent().trim();
                if (!text.isEmpty()) out.println(text);
            }
        }

        if (node.getNodeType() == Node.ELEMENT_NODE) {
            out.println("</" + node.getNodeName() + ">");
        }
    }
}
*/
