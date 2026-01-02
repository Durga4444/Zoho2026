<!--  <!DOCTYPE html>
<html>
<body>
    <center>
    	 <form method="post" action="/task/SignInServlet">
    	 <input type="hidden" name="csrf_token" value="${csrfToken}"> 
         <input type="hidden" name="csrf_token" id="csrfTokenField">
    	 <input placeholder = "Enter email" name = "email" ><br>
    	 <input placeholder = "Enter Password" name = "pw" type="password"><br>
    	 <input type = "submit">
    	
    	</form>
    </center>
    <script>
       /*
       
       function addCSRFToken() {
	      const token = document.cookie.split('CSRF-TOKEN=')[1]?.split(';')[0];
	      document.getElementById("csrfTokenField").value = token;
	    }
	    addCSRFToken();
	    */
	    </script>
    
</body>
</html> -->


<!DOCTYPE html>
<html>
<head>
<title>Movie Ticket Login</title>

<style>
.login-card {
    background: rgba(255, 255, 255, 0.95);
    width: 360px;
    padding: 30px 40px;
    border-radius: 15px;
}
.login-card h3 {
    margin-bottom: 25px;
    color: #ff3d00;
    font-size: 28px;
}
.login-card input {
    width: 100%;
    padding: 14px;
    margin: 10px 0;
    border: 1px solid #ccc;
    border-radius: 8px;
}
.login-card button {
    width: 100%;
    padding: 14px;
    margin-top: 20px;
    background: #ff3d00;
    border: none;
    color: white;
    font-size: 16px;
    border-radius: 8px;
    cursor: pointer;
}
#result {
    margin-top: 15px;
    color: red;
}
</style>
</head>

<body>
<center>
<div class="login-card">
    <form id="loginForm">
        <h3>Movie Ticket Login</h3>

        <input type="email" name="email" placeholder="Email" required>
        <input type="password" name="pw" placeholder="Password" required>

       <!--    <div class="g-recaptcha"  data-sitekey="6LcKQDYsAAAAAIfM1HpkhIlyoRtv1A3g-g-_LezY"></div> -->
        <button type="submit">Login</button>
    </form>

    <div id="result"></div>
</div>
</center>

<script src="https://www.google.com/recaptcha/api.js" async defer></script>

<script>
document.getElementById("loginForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const email = document.querySelector("input[name=email]").value;
    const pw = document.querySelector("input[name=pw]").value;
  //  const captcha = grecaptcha.getResponse();
    const result = document.getElementById("result");

   /*if (!captcha) {
        result.innerText = "Please complete CAPTCHA";
        return;
    }*/

    const params = new URLSearchParams();
    params.append("email", email);
    params.append("pw", pw);
   // params.append("g-recaptcha-response", captcha);

    try {
        const res = await fetch("/task/SignInServlet", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: params.toString()
        });

        const text = await res.text();

        if (res.status === 403) {
            result.innerText = "CAPTCHA verification failed";
            grecaptcha.reset();
            return;
        }

        if (text.trim() === "user")
            window.location.href = "Dashboard.jsp";
        else if (text.trim() === "admin")
            window.location.href = "AdminDB.jsp";
        else
            result.innerText = text;

    } catch (err) {
        result.innerText = "Server error";
        console.error(err);
    }
});
</script>
</body>
</html>
