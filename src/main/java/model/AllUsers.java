package model;

public class AllUsers {
	private int id;
	 private String name;
	 private String email;
	 private String phone;
	 private String role;
	 
	 
	 public AllUsers(int id,String name,String email,String phone, String role)
	 {
		 this.id = id;
		 this.name = name;
		 this.email = email;
		 this.phone = phone;
		 this.role = role;
	 }
	 
	 
	 public int getId() { return id; }
	    public String getName() { return name; }
	    public String getEmail() { return email; }
	    public String getPhoneno() { return phone; }
	    public String getRole() { return role; }
}

