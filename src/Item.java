/**
 * Author: Vuong Phi Long - ITITIU21238
 * Represents an item (product) identified by its asin.
 */
public class Item {
    private String asin;
    private int ratingCount;

    public Item(String asin) { this.asin = asin; }

    public void increaseRatingCount() { ratingCount++; }

    public String getAsin() { return asin; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
}