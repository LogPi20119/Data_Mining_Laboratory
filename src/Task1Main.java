/**
 * Author: Vuong Phi Long - ITITIU21238
 * Entry point for Task 1: build the user-item matrix and export ARFF.
 */
public class Task1Main {
    public static void main(String[] args) throws Exception {
        Controller controller = new Controller();
        controller.loadReviews("data/Health_and_Personal_Care.jsonl", 1_000_000);
        //controller.printStatistics();
        controller.buildMatrix(300, 2);
        controller.writeArff("output/user_item_ratings.arff", "output/item_mapping.csv");
    }
}