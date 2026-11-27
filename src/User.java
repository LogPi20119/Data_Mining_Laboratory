import java.util.HashMap;
import java.util.Map;

/**
 * Author: Vuong Phi Long - ITITIU21238
 * Represents a user and the ratings given by this user (keyed by item asin).
 */
public class User {
    private String userId;
    private int index; // sequential id used in the ARFF file
    private Map<String, Rating> ratings = new HashMap<>();

    public User(String userId) { this.userId = userId; }

    public void addRating(Rating r) { ratings.put(r.getAsin(), r); }
    public Rating getRating(String asin) { return ratings.get(asin); }

    public String getUserId() { return userId; }
    public int getIndex() { return index; }
    public void setIndex(int index) { this.index = index; }
    public Map<String, Rating> getRatings() { return ratings; }
}