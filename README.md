# Lab 8 - Programming 2: Prediction

Introduction to Data Mining - International University, VNU-HCMC  
Author: Vương Phi Long (ITITIU21238)

## Overview
- **Task 1 - Knowledge Representation:** reads the Amazon Reviews 2023 *Health_and_Personal_Care* review data
  with Java (Gson), builds a user-item rating matrix (1,129 users x 300 items, 99.32% sparse) and exports it
  as an ARFF file.
- **Task 2 - Prediction:** uses the Weka API in Java to build C4.5 (J48), Naive Bayes and KNN (IBk)
  classifiers on the matrix and compares them (with a ZeroR baseline) using 10-fold cross-validation.

## Repository structure
| Path | Content |
|---|---|
| `src/` | Java source: `Rating`, `User`, `Item`, `Controller`, `Task1Main`, `RatingPredictionExperiment` |
| `output/` | `user_item_ratings.arff`, `item_mapping.csv`, `prediction_dataset.arff`, `task2_results.txt` |
| `data/sample_1000_reviews.jsonl` | First 1,000 reviews (sample only) |

## Dataset
- Source: Amazon Reviews 2023, category *Health_and_Personal_Care* - https://amazon-reviews-2023.github.io/
- **Full file used in this lab (about 227 MB, zipped):** see the *Releases* page of this repository.
  Unzip it and place `Health_and_Personal_Care.jsonl` in the `data/` folder.

## Requirements
- Java JDK 11 or later
- Put these libraries in a `lib/` folder:
  - `gson-2.10.1.jar` - https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar
  - `weka.jar` (Weka 3.8.x), or https://repo1.maven.org/maven2/nz/ac/waikato/cms/weka/weka-stable/3.8.6/weka-stable-3.8.6.jar

## Build and run (Windows cmd)
```
javac -cp "lib/*" -d bin src/*.java
java -Xmx4g -cp "bin;lib/*" Task1Main
java -Xmx2g --add-opens java.base/java.lang=ALL-UNNAMED -cp "bin;lib/*" RatingPredictionExperiment
```
`Task1Main` creates `output/user_item_ratings.arff` and `output/item_mapping.csv`;
`RatingPredictionExperiment` creates `output/prediction_dataset.arff` and `output/task2_results.txt`.

## Results (Task 2, 10-fold cross-validation, class = item_2, 68 instances)
| Classifier | Accuracy | Kappa |
|---|---|---|
| ZeroR (baseline) | 79.41% | 0.0000 |
| C4.5 (J48) | 79.41% | 0.0000 |
| Naive Bayes | 77.94% | -0.0149 |
| KNN (IBk, k=3) | 79.41% | 0.0000 |