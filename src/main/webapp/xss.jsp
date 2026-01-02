<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="jakarta.servlet.http.Cookie, java.net.URLDecoder, java.nio.charset.StandardCharsets" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Dashboard</title>
</head>
<body>

<%
    String username = null;
    String password = null;

    Cookie[] cookies = request.getCookies();
    if(cookies != null){
        for(Cookie c : cookies){
            if("username".equals(c.getName())){
                username = c.getValue();
            } else if("password".equals(c.getName())){
                password = c.getValue();
            }
        }
    }

    if(username != null){
%>
        <p>Logged in user: <%= username %></p>
<%
    } else {
%>
        <p>No username cookie found.</p>
<%
    }

    if(password != null){
%>
        <p>Password: <%= password %></p>
<%
    } else {
%>
        <p>No password cookie found.</p>
<%
    }
%>

</body>
</html>
