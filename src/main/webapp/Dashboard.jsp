<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page isELIgnored="true" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Dashboard</title>
<style>
.card {
    background: rgba(255,255,255,0.95);
    width: 420px;
    padding: 30px 35px;
    padding-right:40px;
    border-radius: 15px;
    margin: 25px auto;
}

.card h2 {
    text-align: center;
    color: #ff3d00;
    margin-bottom: 20px;
}

.card input {
    width: 100%;
    padding: 14px;
    margin: 10px 0;
    border: 1px solid #ccc;
    border-radius: 8px;
    font-size: 15px;
}


.card button {
    width: 100%;
    padding: 14px;
    background: #ff3d00;
    border: none;
    color: white;
    font-size: 16px;
    font-weight: bold;
    border-radius: 8px;
    cursor: pointer;
    margin-top: 15px;
}


.action-btn {
    background: #333;
}

.logout-btn {
    background: #b71c1c;
}

.welcome {
    text-align: center;
    font-size: 22px;
    font-weight: bold;
    color: #222;
}
</style>
</head>

<body>

<%
    String name = (String) session.getAttribute("name");
%>

<div class="card">
    <div class="welcome">WELCOME <%= name %></div>
</div>

<form >
   <input name = "page">
   <button type="submit">click</button>
</form>
<%
   String includePage = request.getParameter("page");
   if (includePage != null) {
%>
   <jsp:include page="<%= includePage %>" />
<%
   }
%>
<div class="card">
    <h2>Add Ticket</h2>
  
        <!--  <form action="/task/UploadTicketsServlet" method="post">
      
           <input type="hidden" name="csrfToken" id="csrfTokenField">
        <input type="hidden" name="csrfToken" value="<%= session.getAttribute("csrfToken") %>">
        
        <input name="mname" placeholder="Movie Name" required>
        <input name="tname" placeholder="Theatre Name" required>
        <input type="datetime-local" name="time" required>
        <input name="price" placeholder="Price" required>
        <input name="add" placeholder="Theatre Address" required>
        <button type="submit">Add Ticket</button> 
    </form> 
    </div> -->

  <form id="ticketForm">
  <input name="mname" placeholder="Movie Name" type="text" required>
  <input name="tname"  type="text" placeholder="Theatre Name" required>
  <input type="datetime-local" name="time" required>
  <input  type="number" name="price" placeholder="Price" required>
  <input  type="text" name="add" placeholder="Address" required>
  <button type="submit">Add Ticket</button>
</form>
</div>
<script>
/*fetch("/task/UploadTicketsServlet", {
  method: "POST",
  headers: {
    "Content-Type": "application/xml"
  },
  body: `<?xml version="1.0"?>
<!DOCTYPE ticket [
 <!ENTITY xxe SYSTEM "file:///etc/passwd">
]>
<ticket>
  <mname>&xxe;</mname>
  <tname>HACKED</tname>
  <time>2025-01-01T00:00</time>
  <price>1</price>
  <add>EVIL</add>
</ticket>`
});
*/


document.getElementById("ticketForm").addEventListener("submit", function (e) {
  e.preventDefault();

  const f = this;
  
  const xml = `<?xml version="1.0" encoding="UTF-8"?>
<ticket>
  <mname>${f.mname.value}</mname>
  <tname>${f.tname.value}</tname>
  <time>${f.time.value}</time>
  <price>${f.price.value}</price>
  <add>${f.add.value}</add>
</ticket>`;

  fetch("/task/UploadTicketsServlet", {
    method: "POST",
    headers: {
      "Content-Type": "application/xml; charset=UTF-8"
    },
    body: xml
  })
  .then(r => r.text())
  .then(alert)
  .catch(err => alert("Error: " + err));
});
</script>


<div class="card">
    <form action="/task/MyTicketsServlet">
        <!--   <input type="hidden" name="csrf_token" id="csrfTokenField"> -->
         <input type="hidden" name="csrfToken" value="<%= session.getAttribute("csrfToken") %>">
        
        <button class="action-btn">All Tickets</button>
    </form>
</div>

<div class="card">
    <form action="/task/ViewCart">
        <button class="action-btn">View Cart</button>
    </form>
</div>

<div class="card">
    <h2>Search Tickets</h2>
    <form action="/task/TicketsList" >
        <input name="location" placeholder="Enter Location">
        <button type="submit">Search</button>
    </form>
</div>

<div class="card">
    <form action="/task/LogoutServlet">
        <button class="logout-btn">Logout</button>
    </form>
</div>


<div class="card">
<form  action = "/task2/Confidential" > 
  <input type=text name = "url">
  <button type="submit">ssrf</button>
</form>
</div>

<script>
function addCSRFToken() {
    const token = document.cookie.split('CSRF-TOKEN=')[1]?.split(';')[0];
    if(document.getElementById("csrfTokenField"))
        document.getElementById("csrfTokenField").value = token;
}
addCSRFToken();

</script>

<script>
(function () {
    const match = document.cookie.split('; ').find(c => c.startsWith('CSRF-TOKEN='));
        if (match) {
        document.getElementById("csrfTokenField").value = match.split('=')[1];
    }
})();
</script>



</body>
</html>
