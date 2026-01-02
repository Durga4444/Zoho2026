<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Movie Ticket Sign Up</title>

<style>
.signup-card {
	background: rgba(255, 255, 255, 0.95);
	width: 380px;
	padding: 35px 40px;
	border-radius: 18px;
}

.signup-card h2 {
	text-align: center;
	color: #ff3d00;
	margin-bottom: 10px;
}

.signup-card p {
	text-align: center;
	font-size: 14px;
	margin-bottom: 20px;
}

.signup-card a {
	color: #ff3d00;
	font-weight: bold;
}

.signup-card input {
	width: 100%;
	padding: 14px;
	margin: 10px 0;
	border: 1px solid #ccc;
	border-radius: 8px;
	font-size: 15px;
}

.signup-card button {
	width: 100%;
	padding: 14px;
	margin-top: 20px;
	background: #ff3d00;
	border: none;
	color: white;
	font-size: 16px;
	font-weight: bold;
	border-radius: 8px;
}
</style>
</head>

<body>
	<center>
		<div class="signup-card">
			<form action="/task/SignUpServlet" method="post">
				<h2>Movie Ticket Sign Up</h2>
				<p>
					Already have an account? <a href="./SignIn.jsp">Sign In</a>
				</p>

				<input type="hidden" name="csrf_token" id="csrfTokenField">
				<input type="text" name="name" placeholder="Full Name" required>
				<input type="email" name="email" placeholder="Email Address" required> 
				<input type="password" name="pw" placeholder="Password" required>
				 <input type="text" name="phoneno" placeholder="Phone Number" required>

				<button type="submit">Create Account</button>
			</form>
		</div>
	</center>
	<script>
function addCSRFToken() {
    const token = document.cookie.split('CSRF-TOKEN=')[1]?.split(';')[0];
    if (token) {
        document.getElementById("csrfTokenField").value = token;
    }
}
addCSRFToken();
</script>

</body>
</html>
