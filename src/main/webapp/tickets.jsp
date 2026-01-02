<%@ page import="java.util.*" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="model.*" %>

<!DOCTYPE html>
<html>
<head>
<title>Available Tickets</title>

<style>
h2 {
    text-align: center;
    color: #ff3d00;
    margin-top: 30px;
}

h3 {
    text-align: center;
    color: #333;
}

.ticket-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 25px;
    max-width: 1200px;
    margin: 40px auto;
    padding: 20px;
}
.ticket-card {
    padding: 20px;
    border-radius: 15px;
    border: 1px solid #ddd;
}

.ticket-card h3 {
    color: #ff3d00;
    font-size: 22px;
    margin-bottom: 10px;
}

.ticket-card p {
    margin: 6px 0;
    font-size: 15px;
    color: #333;
}

.ticket-card button {
    width: 100%;
    margin-top: 10px;
    padding: 12px;
    background: #ff3d00;
    border: none;
    color: white;
    font-size: 15px;
    font-weight: bold;
    border-radius: 8px;
    cursor: pointer;
}

</style>
</head>

<body>

<h2>Available Tickets</h2>

<%
String usertxt = model.encodeHTML.encodeHTML(request.getParameter("location"));
%>

<h3>Tickets for <%= usertxt != null ? usertxt : "" %></h3>

<div class="ticket-grid">

<%
ArrayList<Tickets> tickets =
    (ArrayList<Tickets>) request.getAttribute("ticketsList2");

if (tickets != null && !tickets.isEmpty()) {
    for (Tickets t : tickets) {
%>

    <div class="ticket-card">

        <h3><%= t.getMovieName() %></h3>

        <p><strong>Theater:</strong> <%= t.getTheaterName() %></p>
        <p><strong>Location:</strong> <%= t.getLocation() %></p>
        <p><strong>Show Time:</strong> <%= t.getShowTime() %></p>

        <form action="/task/BuyTicketServlet" method="post">
            <input type="hidden" name="csrf_token" class="csrfTokenField">
            <input type="hidden" name="ticketId" value="<%= t.getId() %>"/>
            <button type="submit">Buy Ticket</button>
        </form>

        <form action="/task/AddToCart" method="post">
            <input type="hidden" name="csrf_token" class="csrfTokenField">
            <input type="hidden" name="ticketId" value="<%= t.getId() %>"/>
            <button type="submit">Add to Cart</button>
        </form>

    </div>

<%
    }
} else {
%>

    <h3>No tickets available</h3>

<%
}
%>

</div>

<script>
function addCSRFToken() {
    const token = document.cookie.split('CSRF-TOKEN=')[1]?.split(';')[0];
    if (token) {
        document.querySelectorAll(".csrfTokenField")
            .forEach(f => f.value = token);
    }
}
addCSRFToken();
</script>

</body>
</html>
