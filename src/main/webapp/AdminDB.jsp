<%@ page import="java.util.*" %>
<%@ page import="model.AllUsers" %>
<%@ page import="model.Tickets" %>

<!DOCTYPE html>
<html>
<head>
<title>Admin Dashboard</title>

<style>
.container {
    width: 90%;
    margin: auto;
}

.section-title {
    margin: 40px 0 20px;
    font-size: 28px;
    color: #ff3d00;
    text-align: center;
}

.ticket-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 25px;
    justify-content: center;
}

.card {
    width: 260px;
    padding: 20px;
    border-radius: 15px;
}

.card:hover {
    transform: translateY(-5px);
}

.card h3 {
    color: #ff3d00;
    margin-bottom: 10px;
}

.card p {
    font-size: 14px;
    margin: 5px 0;
}

.card button {
    width: 100%;
    padding: 10px;
    margin-top: 15px;
    border: none;
    border-radius: 8px;
    font-weight: bold;
    cursor: pointer;
    transition: 0.3s;
}

.btn-view {
    background: #ff3d00;
    color: white;
}

.btn-view:hover {
    background: #e63600;
}

.btn-danger {
    background: #d32f2f;
    color: white;
}

.btn-danger:hover {
    background: #b71c1c;
}

.center-btn {
    text-align: center;
    margin-bottom: 20px;
}
</style>
</head>

<body>

<div class="container">
<h2 class="section-title">All Users</h2>

<div class="center-btn">
    <form action="/task/AllAvailUsers" method="get">
        <button class="btn-view">View Users</button>
    </form>
</div>

<div class="ticket-grid">
<%
ArrayList<AllUsers> users =
    (ArrayList<AllUsers>) request.getAttribute("LisUsers");

if (users != null && !users.isEmpty()) {
    for (AllUsers u : users) {
%>
    <div class="card">
        <h3><%= u.getName() %></h3>
        <p><b>Email:</b> <%= u.getEmail() %></p>
        <p><b>Phone:</b> <%= u.getPhoneno() %></p>
        <p><b>Role:</b> <%= u.getRole() %></p>

        <form action="/task/AdminServlet" method="get">
            <input type="hidden" name="csrf_token" value="${csrfToken}">
            <input type="hidden" name="userId" value="<%= u.getId() %>">
            <button class="btn-danger">Remove User</button>
        </form>
    </div>
<%
    }
} else {
%>

<%
}
%>
</div>


<h2 class="section-title">All Tickets</h2>

<div class="center-btn">
    <form action="/task/AllTicketsServlet" method="get">
        <button class="btn-view">View Tickets</button>
    </form>
</div>

<div class="ticket-grid">
<%
ArrayList<Tickets> tickets =
    (ArrayList<Tickets>) request.getAttribute("ticketList");

if (tickets != null && !tickets.isEmpty()) {
    for (Tickets t : tickets) {
%>
    <div class="card">
        <h3><%= t.getMovieName() %></h3>
        <p><b>Theatre:</b> <%= t.getTheaterName() %></p>
        <p><b>Location:</b> <%= t.getLocation() %></p>
        <p><b>Show Time:</b> <%= t.getShowTime() %></p>
        <p><b>Price:</b> ₹<%= t.getPrice() %></p>
        <p><b>Status:</b> <%= t.getStatus() %></p>

        <form action="/task/TicketsRemove" method="post">
            <input type="hidden" name="ticketId" value="<%= t.getId() %>">
            <button class="btn-danger">Remove Ticket</button>
        </form>
    </div>
<%
    }
} else {
%>
<%
}
%>
</div>

</div>
</body>
</html>
