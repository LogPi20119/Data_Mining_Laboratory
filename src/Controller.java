import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Author: Vuong Phi Long - ITITIU21238
 * Reads the review dataset, builds the user-item rating matrix
 * and exports it as an ARFF file.
 */
public class Controller {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Item> items = new HashMap<>();

    private List<Item> selectedItems = new ArrayList<>();
    private List<User> selectedUsers = new ArrayList<>();

    /** Reads at most maxReviews lines from a JSONL file. */
    public void loadReviews(String path, int maxReviews) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            String line;
            int count = 0;
            while ((line = br.readLine()) != null && count < maxReviews) {
                JsonObject obj = JsonParser.parseString(line).getAsJsonObject();
                if (!obj.has("user_id") || !obj.has("asin") || !obj.has("rating")) continue;

                String userId = obj.get("user_id").getAsString();
                String asin = obj.get("asin").getAsString();
                double rating = obj.get("rating").getAsDouble();
                String text = obj.has("text") ? obj.get("text").getAsString() : "";

                User user = users.computeIfAbsent(userId, User::new);
                Item item = items.computeIfAbsent(asin, Item::new);
                if (user.getRating(asin) == null) item.increaseRatingCount();
                user.addRating(new Rating(userId, asin, rating, text));
                count++;
            }
            System.out.println("Reviews loaded : " + count);
            System.out.println("Distinct users : " + users.size());
            System.out.println("Distinct items : " + items.size());
        }
    }

    /** Keeps the top numItems items and users with at least minRatedItems ratings among them. */
    public void buildMatrix(int numItems, int minRatedItems) {
        selectedItems = items.values().stream()
                .sorted((a, b) -> Integer.compare(b.getRatingCount(), a.getRatingCount()))
                .limit(numItems)
                .collect(Collectors.toList());

        Set<String> asinSet = selectedItems.stream().map(Item::getAsin).collect(Collectors.toSet());

        selectedUsers = users.values().stream()
                .filter(u -> u.getRatings().keySet().stream().filter(asinSet::contains).count() >= minRatedItems)
                .collect(Collectors.toList());

        int idx = 1;
        for (User u : selectedUsers) u.setIndex(idx++);

        long filled = selectedUsers.stream()
                .mapToLong(u -> u.getRatings().keySet().stream().filter(asinSet::contains).count()).sum();
        double sparsity = 100.0 * (1.0 - (double) filled / ((long) selectedUsers.size() * selectedItems.size()));

        System.out.println("Matrix size    : " + selectedUsers.size() + " users x " + selectedItems.size() + " items");
        System.out.printf("Sparsity       : %.2f%%%n", sparsity);
    }

    /** Prints statistics used to choose the filtering parameters. */
    public void printStatistics() {
        for (int t : new int[]{2, 3, 5}) {
            long n = users.values().stream().filter(u -> u.getRatings().size() >= t).count();
            System.out.println("Users with >= " + t + " ratings: " + n);
        }

        List<Item> sorted = items.values().stream()
                .sorted((a, b) -> Integer.compare(b.getRatingCount(), a.getRatingCount()))
                .collect(Collectors.toList());

        System.out.println("Top 10 items by rating count:");
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            System.out.println("  " + sorted.get(i).getAsin() + " -> " + sorted.get(i).getRatingCount());
        }

        for (int numItems : new int[]{30, 100, 300}) {
            Set<String> asinSet = sorted.stream().limit(numItems)
                    .map(Item::getAsin).collect(Collectors.toSet());
            for (int minRated : new int[]{1, 2, 3}) {
                long count = users.values().stream()
                        .filter(u -> u.getRatings().keySet().stream().filter(asinSet::contains).count() >= minRated)
                        .count();
                System.out.println("numItems=" + numItems + ", minRatedItems=" + minRated + " -> users=" + count);
            }
        }
    }

    /** Writes the user-item rating matrix as an ARFF file. */
    public void writeArff(String arffPath, String mappingPath) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(arffPath), StandardCharsets.UTF_8))) {
            pw.println("@relation user_item_ratings");
            pw.println();
            pw.println("@attribute user_id numeric");
            for (int i = 0; i < selectedItems.size(); i++) {
                pw.println("@attribute item_" + (i + 1) + " numeric");
            }
            pw.println();
            pw.println("@data");
            for (User u : selectedUsers) {
                StringBuilder sb = new StringBuilder();
                sb.append(u.getIndex());
                for (Item it : selectedItems) {
                    Rating r = u.getRating(it.getAsin());
                    sb.append(',').append(r == null ? "?" : String.valueOf(r.getRating()));
                }
                pw.println(sb);
            }
        }
        // Mapping file: item_k -> asin, user index -> original user_id
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(Paths.get(mappingPath), StandardCharsets.UTF_8))) {
            pw.println("item_index,asin,rating_count");
            for (int i = 0; i < selectedItems.size(); i++) {
                Item it = selectedItems.get(i);
                pw.println("item_" + (i + 1) + "," + it.getAsin() + "," + it.getRatingCount());
            }
        }
        System.out.println("ARFF written to: " + arffPath);
    }
}