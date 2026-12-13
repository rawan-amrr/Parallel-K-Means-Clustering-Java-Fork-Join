/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.parallelkmeans.experiments;

import com.parallelkmeans.algorithm.SequentialKMeans;
import com.parallelkmeans.data.DataGenerator;
import com.parallelkmeans.distance.DistanceMetric;
import com.parallelkmeans.distance.EuclideanDistance;
import com.parallelkmeans.initialization.InitializationStrategy;
import com.parallelkmeans.initialization.RandomInitialization;
import com.parallelkmeans.initialization.KMeansPlusPlusInitialization;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.model.KMeansResult;
import com.parallelkmeans.model.Point;

import java.util.List;

public class InitializationComparisonDemo {

    private static final int NUM_POINTS = 1000;
    private static final int DIMENSIONS = 2;
    private static final int K = 4;

    private static final int MAX_ITERATIONS = 300;
    private static final double TOLERANCE = 0.0001;

    private static final int NUM_RUNS = 30;

    private static final long DATA_SEED = 12345L;

    public static void main(String[] args) {

        // Generate ONE fixed dataset for both methods.
        DataGenerator generator = new DataGenerator();

        List<Point> points = generator.generate(
            NUM_POINTS,
            DIMENSIONS,
            K,
            DATA_SEED
        );

        DistanceMetric distanceMetric = new EuclideanDistance();

        SequentialKMeans algorithm = new SequentialKMeans();

        InitializationStrategy randomInitializer =
                new RandomInitialization();

        InitializationStrategy kMeansPlusPlusInitializer =
                new KMeansPlusPlusInitialization();

        System.out.println("======================================");
        System.out.println(" INITIALIZATION COMPARISON");
        System.out.println("======================================");

        System.out.println("Dataset points: " + NUM_POINTS);
        System.out.println("Dimensions: " + DIMENSIONS);
        System.out.println("K: " + K);
        System.out.println("Runs: " + NUM_RUNS);

        System.out.println();

        Summary randomResults = runExperiments(
            "Random Initialization",
            randomInitializer,
            points,
            algorithm,
            distanceMetric
        );

        Summary plusPlusResults = runExperiments(
            "K-Means++ Initialization",
            kMeansPlusPlusInitializer,
            points,
            algorithm,
            distanceMetric
        );

        printComparison(randomResults, plusPlusResults);
    }

    private static Summary runExperiments(
            String methodName,
            InitializationStrategy initializer,
            List<Point> points,
            SequentialKMeans algorithm,
            DistanceMetric distanceMetric) {

        double totalSSE = 0.0;
        double totalIterations = 0.0;

        double totalInitializationMs = 0.0;
        double totalClusteringMs = 0.0;
        double totalPipelineMs = 0.0;

        System.out.println("--------------------------------------");
        System.out.println(methodName);
        System.out.println("--------------------------------------");

        for (int run = 0; run < NUM_RUNS; run++) {

            long seed = 1000L + run;

            KMeansConfig config = new KMeansConfig(
                K,
                MAX_ITERATIONS,
                TOLERANCE,
                seed
            );

            // Measure initialization time.
            long initStart = System.nanoTime();

            List<Centroid> initialCentroids =
                    initializer.initialize(points, K, seed);

            long initTime = System.nanoTime() - initStart;

            // Measure complete fit call externally.
            long clusteringStart = System.nanoTime();

            KMeansResult result = algorithm.fit(
                points,
                initialCentroids,
                config,
                distanceMetric
            );

            long clusteringTime =
                    System.nanoTime() - clusteringStart;

            double initializationMs =
                    initTime / 1_000_000.0;

            double clusteringMs =
                    clusteringTime / 1_000_000.0;

            double pipelineMs =
                    initializationMs + clusteringMs;

            totalSSE += result.getSse();
            totalIterations += result.getIterations();

            totalInitializationMs += initializationMs;
            totalClusteringMs += clusteringMs;
            totalPipelineMs += pipelineMs;

            System.out.printf(
                "Run %02d | SSE: %.4f | Iterations: %d%n",
                run + 1,
                result.getSse(),
                result.getIterations()
            );
        }

        Summary summary = new Summary(
            totalSSE / NUM_RUNS,
            totalIterations / NUM_RUNS,
            totalInitializationMs / NUM_RUNS,
            totalClusteringMs / NUM_RUNS,
            totalPipelineMs / NUM_RUNS
        );

        System.out.println();
        System.out.printf("Average SSE: %.4f%n", summary.avgSSE);
        System.out.printf(
            "Average Iterations: %.2f%n",
            summary.avgIterations
        );
        System.out.printf(
            "Average Initialization Time: %.4f ms%n",
            summary.avgInitializationMs
        );
        System.out.printf(
            "Average Clustering Time: %.4f ms%n",
            summary.avgClusteringMs
        );
        System.out.printf(
            "Average Total Pipeline Time: %.4f ms%n",
            summary.avgPipelineMs
        );

        return summary;
    }

    private static void printComparison(
            Summary random,
            Summary plusPlus) {

        System.out.println();
        System.out.println("======================================");
        System.out.println(" FINAL COMPARISON");
        System.out.println("======================================");

        System.out.printf(
            "%-28s %15s %15s%n",
            "Metric",
            "Random",
            "K-Means++"
        );

        System.out.println(
            "------------------------------------------------------------"
        );

        printRow("Average SSE",
                random.avgSSE, plusPlus.avgSSE);

        printRow("Average Iterations",
                random.avgIterations, plusPlus.avgIterations);

        printRow("Initialization Time (ms)",
                random.avgInitializationMs,
                plusPlus.avgInitializationMs);

        printRow("Clustering Time (ms)",
                random.avgClusteringMs,
                plusPlus.avgClusteringMs);

        printRow("Total Pipeline Time (ms)",
                random.avgPipelineMs,
                plusPlus.avgPipelineMs);

        System.out.println();
        System.out.println("======================================");
        System.out.println(" INTERPRETATION");
        System.out.println("======================================");

        if (plusPlus.avgSSE < random.avgSSE) {
            System.out.println(
                "K-Means++ achieved lower average SSE."
            );
        } else if (plusPlus.avgSSE > random.avgSSE) {
            System.out.println(
                "Random Initialization achieved lower average SSE."
            );
        } else {
            System.out.println(
                "Both methods achieved the same average SSE."
            );
        }

        if (plusPlus.avgIterations < random.avgIterations) {
            System.out.println(
                "K-Means++ needed fewer iterations on average."
            );
        } else if (plusPlus.avgIterations > random.avgIterations) {
            System.out.println(
                "Random Initialization needed fewer iterations on average."
            );
        } else {
            System.out.println(
                "Both methods needed the same average iterations."
            );
        }
    }

    private static void printRow(
            String name,
            double randomValue,
            double plusPlusValue) {

        System.out.printf(
            "%-28s %15.4f %15.4f%n",
            name,
            randomValue,
            plusPlusValue
        );
    }

    private static class Summary {

        private final double avgSSE;
        private final double avgIterations;

        private final double avgInitializationMs;
        private final double avgClusteringMs;
        private final double avgPipelineMs;

        private Summary(
                double avgSSE,
                double avgIterations,
                double avgInitializationMs,
                double avgClusteringMs,
                double avgPipelineMs) {

            this.avgSSE = avgSSE;
            this.avgIterations = avgIterations;
            this.avgInitializationMs = avgInitializationMs;
            this.avgClusteringMs = avgClusteringMs;
            this.avgPipelineMs = avgPipelineMs;
        }
    }
}
