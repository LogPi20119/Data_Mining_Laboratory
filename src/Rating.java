/**
 * Author: Vuong Phi Long - ITITIU21238
 * Represents a single review record (user, item, rating, text).
 */
public class Rating {
    private String userId;
    private String asin;
    private double rating;
    private String text;

    public Rating(String userId, String asin, double rating, String text) {
        this.userId = userId;
        this.asin = asin;
        this.rating = rating;
        this.text = text;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getAsin() { return asin; }
    public void setAsin(String asin) { this.asin = asin; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}