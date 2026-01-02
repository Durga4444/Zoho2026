<%@ page import="java.sql.ResultSet" %>
<!DOCTYPE html>
<html>
<head>
    <title>Your Cart</title>
    <style>
        body { font-family: Arial, sans-serif; background-color: #f9f9f9; }
        .cart-container { width: 70%; margin: auto; }
        .cart-item { border: 1px solid #ccc; padding: 15px; margin-bottom: 10px; border-radius: 5px; }
        .cart-item button { padding: 5px 10px; border: none; background-color: #f44336; color: white; border-radius: 3px; cursor: pointer; }
        .cart-item button:hover { background-color: #d32f2f; }
        .purchased { color: green; font-weight: bold; }
    </style>
</head>
<body>

<div class="cart-container">
<h2>Your Cart</h2>

<%
    ResultSet rs = (ResultSet) request.getAttribute("cartRS");
    if (rs != null && rs.isBeforeFirst()) {
        while (rs.next()) {
            int cartId = rs.getInt("cart_id");
            String movieName = rs.getString("movie_name");
            String theatreName = rs.getString("theatre_name");
            int price = rs.getInt("price");
            String status = rs.getString("status");
%>

<div class="cart-item">
    <p><strong>Movie:</strong> <%= movieName %></p>
    <p><strong>Theatre:</strong> <%= theatreName %></p>
    <p><strong>Price:</strong> ₹<%= price %></p>
    <p>
        <strong>Status:</strong>
        <span class="<%= "PURCHASED".equals(status) ? "purchased" : "" %>">
            <%= status %>
        </span>
    </p>

    <% if ("PENDING".equals(status)) { %>
        <form method="post" action="ViewCart">
            <input type="hidden" name="cartId" value="<%= cartId %>"/>
            <button type="submit">Cancel Ticket</button>
        </form>
    <% } else { %>
        <p>Cannot remove purchased ticket</p>
    <% } %>
</div>

<%
        }
    } else {
%>
<p>Your cart is empty.</p>
<%
    }
%>

</div>
</body>
</html>
