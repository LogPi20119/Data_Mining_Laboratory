import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.lazy.IBk;
import weka.classifiers.rules.ZeroR;
import weka.classifiers.trees.J48;
import weka.core.Instances;
import weka.core.converters.ArffSaver;
import weka.core.converters.ConverterUtils.DataSource;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.NumericToNominal;
import weka.filters.unsupervised.attribute.Remove;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Author: Vuong Phi Long - ITITIU21238
 * Task 2: builds C4.5 (J48), Naive Bayes and KNN (IBk) classifiers on the
 * user-item rating matrix and compares them with 10-fold cross-validation.
 */
public class RatingPredictionExperiment {

    private static final StringBuilder LOG = new StringBuilder();

    private static void log(String message) {
        System.out.println(message);
        LOG.append(message).append(System.lineSeparator());
    }

    public static void main(String[] args) throws Exception {
        // 1. Load the ARFF file produced in Task 1
        Instances raw = DataSource.read("output/user_item_ratings.arff");
        log("Loaded: " + raw.numInstances() + " instances, " + raw.numAttributes() + " attributes");

        // 2. Remove the user_id attribute (first attribute)
        Remove remove = new Remove();
        remove.setAttributeIndices("1");
        remove.setInputFormat(raw);
        Instances data = Filter.useFilter(raw, remove);

        // 3. Select the class attribute: the item with the most ratings
        int classIndex = findMostRatedItem(data);
        data.setClassIndex(classIndex);
        log("Class attribute: " + data.classAttribute().name()
                + " (" + (data.numInstances() - data.attributeStats(classIndex).missingCount) + " ratings)");

        // 4. Keep only instances whose class value is known
        data.deleteWithMissingClass();
        log("Instances with known class: " + data.numInstances());

        // 5. Convert the class attribute from numeric to nominal
        NumericToNominal toNominal = new NumericToNominal();
        toNominal.setAttributeIndices(String.valueOf(classIndex + 1));
        toNominal.setInputFormat(data);
        data = Filter.useFilter(data, toNominal);
        data.setClassIndex(classIndex);

        // 6. Print the class distribution
        int[] counts = data.attributeStats(classIndex).nominalCounts;
        log("Class distribution:");
        for (int v = 0; v < counts.length; v++) {
            log("  rating " + data.classAttribute().value(v) + ": " + counts[v]);
        }

        // 7. Save the prepared dataset
        ArffSaver saver = new ArffSaver();
        saver.setInstances(data);
        saver.setFile(new File("output/prediction_dataset.arff"));
        saver.writeBatch();

        // 8. Build and evaluate the classifiers (same seed = same folds)
        IBk knn = new IBk();
        knn.setKNN(3);

        evaluate("ZeroR (baseline)", new ZeroR(), data);
        evaluate("C4.5 (J48)", new J48(), data);
        evaluate("Naive Bayes", new NaiveBayes(), data);
        evaluate("KNN (IBk, k=3)", knn, data);

        Files.write(Paths.get("output/task2_results.txt"),
                LOG.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Returns the index of the attribute with the fewest missing values. */
    private static int findMostRatedItem(Instances data) {
        int best = 0;
        int bestMissing = Integer.MAX_VALUE;
        for (int i = 0; i < data.numAttributes(); i++) {
            int missing = data.attributeStats(i).missingCount;
            if (missing < bestMissing) {
                bestMissing = missing;
                best = i;
            }
        }
        return best;
    }

    private static void evaluate(String name, Classifier classifier, Instances data) throws Exception {
        Evaluation eval = new Evaluation(data);
        eval.crossValidateModel(classifier, data, 10, new Random(1));

        log("");
        log("==================== " + name + " ====================");
        log(eval.toSummaryString());
        log(eval.toClassDetailsString());
        log(eval.toMatrixString());
        log(String.format("RESULT | %-18s | Accuracy=%.2f%% | Kappa=%.4f | W.Recall=%.4f | W.Precision=%s | W.F1=%s | MAE=%.4f | RMSE=%.4f",
                name, eval.pctCorrect(), eval.kappa(), eval.weightedRecall(),
                formatMetric(eval.weightedPrecision()), formatMetric(eval.weightedFMeasure()),
                eval.meanAbsoluteError(), eval.rootMeanSquaredError()));
    }

    /** Formats a metric, showing "n/a" when it is undefined (NaN). */
    private static String formatMetric(double value) {
        return Double.isNaN(value) ? "n/a" : String.format("%.4f", value);
    }
}