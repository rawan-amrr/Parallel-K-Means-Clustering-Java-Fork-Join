
package com.parallelkmeans.experiments;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.List;
import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;

public class VisualizationDemo {

    public static void main(String[] args) throws IOException {
        try (BufferedWriter writer = createResultsFile()) {
       ExperimentRunner runner = new ExperimentRunner();
        String[] datasetPaths = {
            "experiments-data/small.csv",
            "experiments-data/medium.csv",
            "data/visualization_dataset.csv"
        };
        int[] kValues = {2, 4, 6};
        for (String datasetPath : datasetPaths) {

           List<Point> points = runner.loadDataset(datasetPath);

            String datasetName = datasetPath.contains("small") ? "small"
                : datasetPath.contains("medium") ? "medium" : "large";

            System.out.println("\nDataset: " + datasetPath);
            System.out.println("Number of points: " + points.size());

       for (int k : kValues) {
                System.out.println("\nK = " + k);
                long seed = 42;
                List<Centroid> initialCentroids =
                        runner.initializeCentroids(points, k, seed);
                KMeansConfig config = runner.createConfig(
                        k,
                        100,
                        0.0001,
                        seed
                );
                long sequentialTime = runner.measureSequentialTime(
                        points,
                        initialCentroids,
                        config
                );
                long parallelTime = runner.measureParallelTime(
                        points,
                        initialCentroids,
                        config
                );
                boolean sameAssignments = runner.compareAssignments();
                          writer.write(
                  datasetName + "," +
                  points.size() + "," +
                   k + "," +
                 sequentialTime / 1_000_000.0 + "," +
                 parallelTime / 1_000_000.0 + "," +
                 runner.getSequentialResult().getSse() + "," +
                 runner.getParallelResult().getSse() + "," +
                  runner.getSequentialResult().getIterations() + "," +
                  runner.getParallelResult().getIterations() + "," +
                   sameAssignments
               );

writer.newLine();
                System.out.println("Assignments Match: " + sameAssignments);
                System.out.println("Sequential Time: " + sequentialTime / 1_000_000.0 + " ms");
                System.out.println("Parallel Time: " + parallelTime / 1_000_000.0 + " ms");
                System.out.println("Sequential SSE: "
                   + runner.getSequentialResult().getSse());

                System.out.println("Parallel SSE: "
                  + runner.getParallelResult().getSse());

                System.out.println("Sequential Iterations: "
                   + runner.getSequentialResult().getIterations());

                System.out.println("Parallel Iterations: "
                  + runner.getParallelResult().getIterations());
                runner.saveSequentialPlot(
                        points,
                        "results/charts/" + datasetName + "_k" + k + "_sequential.png"
                );
                runner.saveParallelPlot(
                        points,
                        "results/charts/" + datasetName + "_k" + k + "_parallel.png"
                );
                runner.saveSequentialMovementPlot(
                 "results/charts/" + datasetName + "_k" + k + "_sequential_movement.png"
                 );

                runner.saveParallelMovementPlot(
                 "results/charts/" + datasetName + "_k" + k + "_parallel_movement.png"
                  );

              runner.saveSequentialEvolutionPlots(
                  points,
               "results/charts/evolution/"
                 + datasetName + "_k" + k + "_sequential"
               );

           runner.saveParallelEvolutionPlots(
                 points,
              "results/charts/evolution/"
             + datasetName + "_k" + k + "_parallel"
               );

            }
        }
      } 
    }
       private static BufferedWriter createResultsFile() throws IOException {
         Path resultsPath = Paths.get("results/charts/experiment_results.csv");

         Files.createDirectories(resultsPath.getParent());

         BufferedWriter writer = Files.newBufferedWriter(
                resultsPath,
                 StandardOpenOption.CREATE,
                 StandardOpenOption.TRUNCATE_EXISTING
           );

          writer.write("Dataset,Points,K,Sequential Time (ms),Parallel Time (ms),"
              + "Sequential SSE,Parallel SSE,Sequential Iterations,"
             + "Parallel Iterations,Assignments Match");
            writer.newLine();
        return writer;
           }
      }