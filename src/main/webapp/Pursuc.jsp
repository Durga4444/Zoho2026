<!DOCTYPE html>
<html>
<head>
    <title>Ticket Purchased</title>
</head>
<body>

<h3>Ticket Purchased Successfully!</h3>

<p>Ticket ID: ${ticketId}</p>
<p>Status: ${status}</p>

 <a href="${pageContext.request.contextPath}/ViewInvoice?file=invoice_${invoiceId}.txt"  target="_blank"> 
<!--  <a href="${pageContext.request.contextPath}/ViewInvoice?invoiceId=${invoiceId}"  target="_blank"> -->

    <button style="color:red;">View Invoice</button>
</a>
</body>
</html>   

