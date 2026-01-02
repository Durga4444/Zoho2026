package model;
public class Tickets {
    private String id;
    private String movieName;
    private String showTime;
    private String theaterName;
    private String location;
    private String price;
    private String status;

    public Tickets(String id, String movieName, String showTime, String theaterName, String location, String price, String status) {
        this.id = id;
        this.movieName = movieName;
        this.showTime = showTime;
        this.theaterName = theaterName;
        this.location = location;
        this.price = price;
        this.status = status;
    }

    public String getId() { return id; }
    public String getMovieName() { return movieName; }
    public String getShowTime() { return showTime; }
    public String getTheaterName() { return theaterName; }
    public String getLocation() { return location; }
    public String getPrice() { return price; }
    public String getStatus() { return status; }
}
