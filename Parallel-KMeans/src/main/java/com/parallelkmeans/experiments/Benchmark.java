
package com.parallelkmeans.experiments;

import com.parallelkmeans.algorithm.KMeans;
import com.parallelkmeans.algorithm.ParallelKMeans;
import com.parallelkmeans.algorithm.SequentialKMeans;
import com.parallelkmeans.data.BenchmarkDatasets;
import com.parallelkmeans.distance.DistanceMetric;
import com.parallelkmeans.distance.EuclideanDistance;
import com.parallelkmeans.initialization.InitializationStrategy;
import com.parallelkmeans.initialization.RandomInitialization;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.model.KMeansResult;
import com.parallelkmeans.model.ParallelConfig;
import com.parallelkmeans.model.Point;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Benchmark {

    private static final int WARMUP_RUNS = 2;
    private static final int MEASURED_RUNS = 5;
    private static final int MAX_ITERATIONS = 50;
    private static final double TOLERANCE = 1e-4;
    private static final int DEFAULT_CHUNK_THRESHOLD = 1000;

    private static final List<Integer> THREAD_COUNTS =
            List.of(1, 2, 4, 8);

    public static void main(String[] args) throws IOException {
        runAllBenchmarks(Path.of("results", "benchmarks.csv"));
    }

    public static void runAllBenchmarks(Path outputCsvPath)
            throws IOException {

        DistanceMetric metric = new EuclideanDistance();

        InitializationStrategy initializer =
                new RandomInitialization();

        KMeans sequentialSolver = new SequentialKMeans();

        Path parent = outputCsvPath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                outputCsvPath,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            writer.write(
                    "DatasetSize,Dimensions,K,Threads,ChunkThreshold,"
                    + "Runs,Algorithm,Iteration,IterationAvgMs,"
                    + "TotalAvgMs,Speedup,SSE,Iterations,SampleCount"
            );

            writer.newLine();
            writer.flush();

            for (int size : BenchmarkDatasets.SIZES) {

                System.out.println(
                        "\n========== Dataset Size: " + size + " =========="
                );

                List<Point> dataset =
                        BenchmarkDatasets.create(size);

                for (int k : BenchmarkDatasets.K_VALUES) {

                    if (k > dataset.size()) {
                        continue;
                    }

                    System.out.println("\nStarting K = " + k);

                    List<Centroid> initialCentroids =
                            initializer.initialize(
                                    dataset,
                                    k,
                                    BenchmarkDatasets.SEED
                            );

                    KMeansConfig config = new KMeansConfig(
                            k,
                            MAX_ITERATIONS,
                            TOLERANCE,
                            BenchmarkDatasets.SEED
                    );

                    Measurement seqMeasurement =
                            measureAlgorithm(
                                    sequentialSolver,
                                    dataset,
                                    initialCentroids,
                                    config,
                                    metric
                            );

                    KMeansResult seqResult =
                            seqMeasurement.lastResult;

                    writeRows(
                            writer,
                            size,
                            k,
                            0,
                            "Sequential",
                            seqMeasurement,
                            DEFAULT_CHUNK_THRESHOLD,
                            seqResult.getSse(),
                            seqResult.getIterations(),
                            seqMeasurement.averageTotalMillis,
                            true
                    );

                    writer.flush();

                    System.out.println(
                            "Sequential completed | Size = "
                            + size + " | K = " + k
                    );

                    for (int threads : THREAD_COUNTS) {

                        ParallelConfig parallelConfig =
                                new ParallelConfig(
                                        threads,
                                        DEFAULT_CHUNK_THRESHOLD
                                );

                        KMeans parallelSolver =
                                new ParallelKMeans(parallelConfig);

                        Measurement parMeasurement =
                                measureAlgorithm(
                                        parallelSolver,
                                        dataset,
                                        initialCentroids,
                                        config,
                                        metric
                                );

                        KMeansResult parResult =
                                parMeasurement.lastResult;

                        double speedup =
                                parMeasurement.averageTotalMillis > 0.0
                                ? seqMeasurement.averageTotalMillis
                                    / parMeasurement.averageTotalMillis
                                : 0.0;

                        writeRows(
                                writer,
                                size,
                                k,
                                threads,
                                "Parallel",
                                parMeasurement,
                                DEFAULT_CHUNK_THRESHOLD,
                                parResult.getSse(),
                                parResult.getIterations(),
                                speedup,
                                false
                        );

                        writer.flush();

                        System.out.println(
                                "Parallel completed | Size = "
                                + size + " | K = " + k
                                + " | Threads = " + threads
                        );
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Benchmark completed successfully.");
        System.out.println("Results saved to: " + outputCsvPath);
    }

    private static Measurement measureAlgorithm(
            KMeans algorithm,
            List<Point> points,
            List<Centroid> initialCentroids,
            KMeansConfig config,
            DistanceMetric metric) {

        for (int w = 0; w < WARMUP_RUNS; w++) {
            algorithm.fit(
                    points,
                    initialCentroids,
                    config,
                    metric
            );
        }

        long totalNanos = 0L;

        List<Long> iterationSums = new ArrayList<>();
        List<Integer> iterationCounts = new ArrayList<>();

        KMeansResult lastResult = null;

        for (int r = 0; r < MEASURED_RUNS; r++) {

            long start = System.nanoTime();

            KMeansResult result = algorithm.fit(
                    points,
                    initialCentroids,
                    config,
                    metric
            );

            long end = System.nanoTime();

            totalNanos += end - start;

            lastResult = result;

            List<Long> times =
                    result.getIterationTimesNanos();

            for (int i = 0; i < times.size(); i++) {

                while (iterationSums.size() <= i) {
                    iterationSums.add(0L);
                    iterationCounts.add(0);
                }

                iterationSums.set(
                        i,
                        iterationSums.get(i) + times.get(i)
                );

                iterationCounts.set(
                        i,
                        iterationCounts.get(i) + 1
                );
            }
        }

        double averageTotalMillis =
                (totalNanos / 1_000_000.0) / MEASURED_RUNS;

        return new Measurement(
                averageTotalMillis,
                iterationSums,
                iterationCounts,
                lastResult
        );
    }

    private static void writeRows(
            BufferedWriter writer,
            int datasetSize,
            int k,
            int threads,
            String algorithm,
            Measurement measurement,
            int chunkThreshold,
            double sse,
            int iterations,
            double speedup,
            boolean sequential) throws IOException {

        for (int i = 0; i < measurement.iterationSums.size(); i++) {

            int sampleCount =
                    measurement.iterationCounts.get(i);

            if (sampleCount == 0) {
                continue;
            }

            double iterationAvgMs =
                    measurement.iterationSums.get(i)
                    / (double) sampleCount
                    / 1_000_000.0;

            String row = String.format(
                    Locale.US,
                    "%d,%d,%d,%d,%d,%d,%s,%d,%.6f,%.4f,%s,%.6f,%d,%d",
                    datasetSize,
                    BenchmarkDatasets.DIMENSIONS,
                    k,
                    threads,
                    chunkThreshold,
                    MEASURED_RUNS,
                    algorithm,
                    i + 1,
                    iterationAvgMs,
                    measurement.averageTotalMillis,
                    sequential ? "" : String.format(
                            Locale.US, "%.4f", speedup
                    ),
                    sse,
                    iterations,
                    sampleCount
            );

            writer.write(row);
            writer.newLine();
        }
    }

    private static class Measurement {

        private final double averageTotalMillis;
        private final List<Long> iterationSums;
        private final List<Integer> iterationCounts;
        private final KMeansResult lastResult;

        private Measurement(
                double averageTotalMillis,
                List<Long> iterationSums,
                List<Integer> iterationCounts,
                KMeansResult lastResult) {

            this.averageTotalMillis = averageTotalMillis;
            this.iterationSums = iterationSums;
            this.iterationCounts = iterationCounts;
            this.lastResult = lastResult;
        }
    }
}
