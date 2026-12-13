# Parallel-K-Means-Clustering-Java-Fork-Join
K-Means is an unsupervised algorithmThe objective is to group similar points while minimizing the within-cluster sum of squared distances. The goal of this project is to implement K-Means in Java in two forms: a sequential version and a parallel version. The project compares their correctness and how parallel processing affects execution time


## 1. Project Overview

This project implements the K-Means clustering algorithm using both **Sequential Processing** and **Parallel Processing** in Java.

The parallel implementation uses the **Fork/Join Framework** to divide the assignment of data points into smaller tasks that can run concurrently, reducing execution time for larger datasets.

The project compares both implementations in terms of:
- Execution time.
- Speedup.
- Sum of Squared Errors (SSE).
- Number of iterations.
- Clustering correctness.

## 2. Features

- Sequential K-Means implementation.
- Parallel K-Means implementation using Java Fork/Join.
- Recursive task decomposition for parallel point assignment.
- Parallel result reduction and centroid updates.
- Configurable number of clusters (K).
- Configurable thread count and chunk threshold.
- Synthetic dataset generation.
- CSV dataset loading.
- SSE calculation.
- Sequential vs. Parallel performance comparison.
- Cluster visualization and centroid movement.
- Iteration-by-iteration visualization.
- Elbow Method for selecting a suitable K.
- K-Means++ initialization as an additional feature.

## 3. Technologies Used

- **Java:** Main programming language.
- **Java Fork/Join Framework:** Parallel task execution.
- **Java Swing:** Graphical User Interface.
- **Java AWT (Graphics2D):** Custom visualization and drawing.
- **BufferedImage:** Creating visualization images.
- **ImageIO:** Saving visualizations as PNG files.
- **Maven:** Project build and dependency management.

No external charting library is required; visualizations are implemented using Java's built-in graphics APIs.

## 4. Project Structure

The project is organized into the following packages:

| Package | Responsibility |
|---|---|
| `model` | Data structures such as Point, Centroid, and result classes. |
| `sequential` | Sequential K-Means implementation. |
| `parallel` | Parallel K-Means, Fork/Join tasks, and reduction logic. |
| `experiments` | Running experiments and comparing performance. |
| `visualization` | Cluster plots and iteration visualizations. |
| `gui` | Graphical user interface. |
| `data` | Dataset loading and generation. |

*Note: Package names above describe the logical organization; check the actual source folders for the exact package names.*

## 5. How the Parallel Implementation Works

The parallel implementation uses Java's Fork/Join Framework.

1. `ParallelKMeans` starts the parallel clustering process.
2. `ParallelAssignmentTask` divides the dataset into smaller chunks.
3. Each task assigns its assigned points to the nearest centroid.
4. Each task returns a `PartialResult` containing assignments, cluster sums, and cluster counts.
5. `ParallelReduction` combines the partial results.
6. The centroids are updated using the combined sums and counts.
7. The algorithm repeats until the stopping condition is reached or the maximum number of iterations is reached.

The Fork/Join operations `fork()`, `compute()`, and `join()` are used to manage task execution.

## 6. Running the Project

### Requirements
- Java Development Kit (JDK).
- NetBeans IDE or another Java IDE.
- Maven.

### Using NetBeans

1. Open NetBeans.
2. Select **File → Open Project**.
3. Select the project folder.
4. Wait for Maven to load the project.
5. Run the GUI entry point (`KMeansGUI`) to open the application.
6. Select a dataset and the desired number of clusters.
7. Click **Run Comparison** to execute both implementations and compare their results.

### GUI Features

- Select a dataset.
- Choose the number of clusters (K).
- Run Sequential and Parallel K-Means.
- Compare execution times and speedup.
- View final cluster visualizations.
- Navigate through iteration visualizations.
- Run Elbow Method analysis to examine different K values.

## 7. Performance Experiments

The experiments compare Sequential and Parallel K-Means using different:

- Dataset sizes: 10,000, 50,000, and 100,000 points.
- Numbers of clusters: K = 4, 10, and 20.
- Thread counts: 1, 2, 4, and 8.
- Chunk threshold: 1,000.
- Number of measured runs: 5.

The same datasets and initial centroids are used for fair comparisons.

### Performance Metrics

**Execution Time:** Time required to complete clustering.

**Speedup:**

`Speedup = Sequential Execution Time / Parallel Execution Time`

**SSE (Sum of Squared Errors):** Measures the sum of squared distances between data points and their assigned centroids.

The experiments also compare the final cluster assignments to verify correctness.

## 8. Visualization

The project provides:
- Final cluster plots.
- Centroid positions.
- Centroid movement across iterations.
- Iteration-by-iteration cluster evolution.
- Elbow Method chart.

The visualizations are generated using Java AWT and saved as PNG images.

## 9. Project Goals

The main goals are to:
- Understand and implement K-Means clustering.
- Apply parallel processing using Fork/Join.
- Compare sequential and parallel performance.
- Analyze the impact of dataset size, cluster count, and thread count.
- Evaluate the correctness and efficiency of parallel execution.

## 10. Authors

**Team:** Parallel Processing Project Team

**Course:** Parallel Processing

**Project:** Parallel K-Means Clustering Using Java Fork/Join
