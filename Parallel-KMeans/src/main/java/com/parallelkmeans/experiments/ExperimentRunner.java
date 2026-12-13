package com.parallelkmeans.experiments;

import java.io.IOException;
import java.util.List;
import com.parallelkmeans.initialization.RandomInitialization;
import com.parallelkmeans.data.DatasetLoader;
import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.distance.EuclideanDistance;
import com.parallelkmeans.algorithm.SequentialKMeans;
import com.parallelkmeans.algorithm.ParallelKMeans;
import com.parallelkmeans.model.ParallelConfig;
import com.parallelkmeans.model.KMeansResult;

public class ExperimentRunner {
    private final DatasetLoader datasetLoader = new DatasetLoader();
    private final RandomInitialization initialization = new RandomInitialization();
    private final EuclideanDistance distanceMetric = new EuclideanDistance();
    private final SequentialKMeans sequentialKMeans = new SequentialKMeans();
    private final ParallelConfig parallelConfig = new ParallelConfig(4, 100);
    private final ParallelKMeans parallelKMeans = new ParallelKMeans(parallelConfig);
    private final ClusterVisualizer visualizer = new ClusterVisualizer();
    private KMeansResult sequentialResult;
    private long sequentialTime;
    private KMeansResult parallelResult;
    private long parallelTime;
    private static final int BENCHMARK_RUNS = 5;
    public List<Point> loadDataset(String filePath) throws IOException {
    return datasetLoader.load(filePath);
  }

public List<Centroid> initializeCentroids(
        List<Point> points,
        int k,
        long seed) {
    return initialization.initialize(points, k, seed);
  }
  public KMeansConfig createConfig(
        int k,
        int maxIterations,
        double tolerance,
        long seed) {
    return new KMeansConfig(k, maxIterations, tolerance, seed, true);
   }
   public KMeansResult runSequential(
        List<Point> points,
        List<Centroid> initialCentroids,
        KMeansConfig config) {
    return sequentialKMeans.fit(
            points,
            initialCentroids,
            config,
            distanceMetric
    );
   }
   public KMeansResult runParallel(
        List<Point> points,
        List<Centroid> initialCentroids,
        KMeansConfig config) {

    return parallelKMeans.fit(
            points,
            initialCentroids,
            config,
            distanceMetric
    );
   }
  
   public long measureSequentialTime(
        List<Point> points,
        List<Centroid> initialCentroids,
        KMeansConfig config) {
    long totalTime = 0;
    for (int i = 0; i < BENCHMARK_RUNS; i++) {
        long startTime = System.nanoTime();
        sequentialResult = runSequential(
                points,
                initialCentroids,
                config
             );

        long endTime = System.nanoTime();
        if (i > 0) {
            totalTime += endTime - startTime;
          }
       }
      sequentialTime = totalTime / (BENCHMARK_RUNS - 1);
      return sequentialTime;
     }
     public long measureParallelTime(
        List<Point> points,
        List<Centroid> initialCentroids,
        KMeansConfig config) {
    long totalTime = 0;
    for (int i = 0; i < BENCHMARK_RUNS; i++) {
        long startTime = System.nanoTime();
        parallelResult = runParallel(
                points,
                initialCentroids,
                config
            );
        long endTime = System.nanoTime();
        if (i > 0) {
            totalTime += endTime - startTime;
        }
      }
     parallelTime = totalTime / (BENCHMARK_RUNS - 1);
     return parallelTime;
     }
  
  public KMeansResult getSequentialResult() {
    return sequentialResult;
  }
  public KMeansResult getParallelResult() {
    return parallelResult;
  }
  public long getSequentialTime() {
    return sequentialTime;
  }
  public long getParallelTime() {
    return parallelTime;
  }
  public void saveSequentialPlot(
        List<Point> points,
        String outputPath) throws IOException {

    if (sequentialResult == null) {
        throw new IllegalStateException(
                "Sequential result is not available. Run Sequential K-Means first."
        );
    }

    visualizer.saveClusterPlot(
            points,
            sequentialResult,
            outputPath
    );
  }
  public void saveParallelPlot(
        List<Point> points,
        String outputPath) throws IOException {

    if (parallelResult == null) {
        throw new IllegalStateException(
                "Parallel result is not available. Run Parallel K-Means first."
        );
    }

    visualizer.saveClusterPlot(
            points,
            parallelResult,
            outputPath
           );
      }
   public void saveSequentialMovementPlot(
        String outputPath) throws IOException {

    if (sequentialResult == null) {
        throw new IllegalStateException(
                "Sequential result is not available."
           );
       }
    visualizer.saveCentroidMovementPlot(
            sequentialResult,
            outputPath
           );
        }
       public void saveParallelMovementPlot(
        String outputPath) throws IOException {
    if (parallelResult == null) {
        throw new IllegalStateException(
                "Parallel result is not available."
              );
       }
    visualizer.saveCentroidMovementPlot(
            parallelResult,
            outputPath
            );
        }
   public boolean compareAssignments() {
    if (sequentialResult == null || parallelResult == null) {
        throw new IllegalStateException(
                "Both Sequential and Parallel results must be available."
        );
       }
    int[] sequentialAssignments = sequentialResult.getAssignments();
    int[] parallelAssignments = parallelResult.getAssignments();
    if (sequentialAssignments.length != parallelAssignments.length) {
        return false;
       }
    for (int i = 0; i < sequentialAssignments.length; i++) {
        if (sequentialAssignments[i] != parallelAssignments[i]) {
            return false;
        }
    }
    return true;
  }

public void saveSequentialEvolutionPlots(
        List<Point> points,
        String outputDirectory) throws IOException {

    if (sequentialResult == null) {
        throw new IllegalStateException(
                "Sequential result is not available."
        );
    }

    visualizer.saveClusterEvolutionPlots(
            points,
            sequentialResult,
            outputDirectory
    );
}

public void saveParallelEvolutionPlots(
        List<Point> points,
        String outputDirectory) throws IOException {

    if (parallelResult == null) {
        throw new IllegalStateException(
                "Parallel result is not available."
        );
    }

    visualizer.saveClusterEvolutionPlots(
            points,
            parallelResult,
            outputDirectory
    );
  }
  public double[][] calculateElbow(
        List<Point> points,
        int minK,
        int maxK,
        long seed) {

    if (points == null || points.isEmpty()) {
        throw new IllegalArgumentException("Dataset is empty.");
    }

    if (minK < 1 || maxK < minK || maxK > points.size()) {
        throw new IllegalArgumentException("Invalid K range.");
    }

    double[][] results = new double[maxK - minK + 1][2];

    for (int k = minK; k <= maxK; k++) {

        List<Centroid> initialCentroids =
                initialization.initialize(points, k, seed);

        KMeansConfig config =
                new KMeansConfig(k, 100, 0.0001, seed);

        KMeansResult result = sequentialKMeans.fit(
                points,
                initialCentroids,
                config,
                distanceMetric
        );

        results[k - minK][0] = k;
        results[k - minK][1] = result.getSse();
    }

    return results;
}

} 
