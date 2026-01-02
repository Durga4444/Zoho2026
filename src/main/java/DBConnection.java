import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
	
	private static Connection conn = null;

	public static Connection getConnection() {

	  
		try {
			String url = "jdbc:mysql://localhost:3306/mtickets?allowMultiQueries=true";
			String user = "task";
			String password = "Zoho@chennai4";
			Class.forName("com.mysql.cj.jdbc.Driver"); 
			conn = DriverManager.getConnection(url, user, password);
			
			System.out.println("DB connected");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return conn;
	}
}