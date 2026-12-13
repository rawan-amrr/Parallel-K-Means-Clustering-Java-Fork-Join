/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.parallelkmeans;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.parallelkmeans.algorithm.KMeans;
import com.parallelkmeans.algorithm.ParallelKMeans;
import com.parallelkmeans.algorithm.SequentialKMeans;
import com.parallelkmeans.data.DataGenerator;
import com.parallelkmeans.data.DatasetLoader;
import com.parallelkmeans.distance.DistanceMetric;
import com.parallelkmeans.distance.EuclideanDistance;
import com.parallelkmeans.initialization.RandomInitialization;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.model.KMeansResult;
import com.parallelkmeans.model.ParallelConfig;
import com.parallelkmeans.model.Point;

/**
 * Demo: runs Sequential vs Parallel K-Means on the SAME dataset with the SAME
 * initial centroids, then prints time, iterations, SSE, speedup and whether
 * the final assignments are identical.
 *

 *   java -cp target/classes com.parallelkmeans.Demo
 *   java -cp target/classes com.parallelkmeans.Demo 50000 6 8
 *   java -cp target/classes com.parallelkmeans.Demo 0 4 4 data/visualization_dataset.csv
 */
public class Demo {

    private static final long SEED = 42L;
    private static final int DIMENSIONS = 10;
    private static final int TRUE_CLUSTERS = 10;
    private static final int MAX_ITERATIONS = 50;
    private static final double TOLERANCE = 1e-4;
    private static final int CHUNK_THRESHOLD = 1000;
    private static final int WARMUP_RUNS = 2;
    private static final int MEASURED_RUNS = 3;

    public static void main(String[] args) throws IOException {
        int numPoints = args.length > 0 ? Integer.parseInt(args[0]) : 100_000;
        int k = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        int threads = args.length > 2 ? Integer.parseInt(args[2]) : 4;
        String csvPath = args.length > 3 ? args[3] : null;

        // 1) Dataset
        List<Point> points;
        String source;
        if (csvPath != null) {
            points = new DatasetLoader().load(csvPath);
            source = "CSV file: " + csvPath;
        } else {
            points = new DataGenerator().generate(numPoints, DIMENSIONS, TRUE_CLUSTERS, SEED);
            source = "generated (seed=" + SEED + ")";
        }

        System.out.println("=============================================");
        System.out.println("   Parallel K-Means Demo (Fork/Join)");
        System.out.println("=============================================");
        System.out.println("Dataset      : " + source);
        System.out.println("Points       : " + points.size());
        System.out.println("Dimensions   : " + points.get(0).getDimensions());
        System.out.println("K            : " + k);
        System.out.println("Threads      : " + (threads == 0 ? "all cores" : threads)
                + " (cores available: " + Runtime.getRuntime().availableProcessors() + ")");
        System.out.println("Threshold    : " + CHUNK_THRESHOLD + " points per task");
        System.out.println("Max iter/tol : " + MAX_ITERATIONS + " / " + TOLERANCE);

        // 2) Same initial 
        DistanceMetric metric = new EuclideanDistance();
        List<Centroid> initial = new RandomInitialization().initialize(points, k, SEED);
        KMeansConfig config = new KMeansConfig(k, MAX_ITERATIONS, TOLERANCE, SEED);

        KMeans sequential = new SequentialKMeans();
        KMeans parallel = new ParallelKMeans(new ParallelConfig(threads, CHUNK_THRESHOLD));

        // 3) Warm
        System.out.println("\nWarming up JVM (" + WARMUP_RUNS + " runs each)...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sequential.fit(points, initial, config, metric);
            parallel.fit(points, initial, config, metric);
        }

        // 4) Measured runs (average)
        System.out.println("Measuring (" + MEASURED_RUNS + " runs each)...\n");
        KMeansResult seqResult = null;
        KMeansResult parResult = null;
        double seqMs = 0;
        double parMs = 0;
        for (int i = 0; i < MEASURED_RUNS; i++) {
            seqResult = sequential.fit(points, initial, config, metric);
            seqMs += seqResult.getTotalTimeMillis();
            parResult = parallel.fit(points, initial, config, metric);
            parMs += parResult.getTotalTimeMillis();
        }
        seqMs /= MEASURED_RUNS;
        parMs /= MEASURED_RUNS;

        // 5) Report
        System.out.println("---------------------------------------------");
        System.out.printf("%-12s %12s %12s %14s%n", "", "Time (ms)", "Iterations", "SSE");
        System.out.printf("%-12s %12.2f %12d %14.4f%n",
                "Sequential", seqMs, seqResult.getIterations(), seqResult.getSse());
        System.out.printf("%-12s %12.2f %12d %14.4f%n",
                "Parallel", parMs, parResult.getIterations(), parResult.getSse());
        System.out.println("---------------------------------------------");

        double seqPerIter = seqMs / seqResult.getIterations();
        double parPerIter = parMs / parResult.getIterations();
        System.out.printf("Time per iteration : sequential %.3f ms | parallel %.3f ms%n",
                seqPerIter, parPerIter);
        System.out.printf("Speedup            : %.2fx %s%n", seqMs / parMs,
                seqMs / parMs >= 1.0 ? "(parallel faster)" : "(sequential faster - overhead dominates)");

        // 6) Correctness check
        boolean sameAssign = Arrays.equals(seqResult.getAssignments(), parResult.getAssignments());
        boolean sameIter = seqResult.getIterations() == parResult.getIterations();
        double sseDiff = Math.abs(seqResult.getSse() - parResult.getSse());
        boolean sameSse = sseDiff <= 1e-6 * Math.max(1.0, seqResult.getSse());

        System.out.println("\nCorrectness check:");
        System.out.println("  Assignments identical : " + sameAssign);
        System.out.println("  Same iteration count  : " + sameIter);
        System.out.println("  SSE difference        : " + sseDiff + (sameSse ? " (OK)" : " (MISMATCH)"));
        System.out.println(sameAssign && sameIter && sameSse
                ? "\nRESULT: Sequential and Parallel produce the same clustering."
                : "\nRESULT: MISMATCH between Sequential and Parallel!");

        System.out.println("\nFinal centroids (first 3 dims):");
        List<Centroid> c = parResult.getCentroids();
        for (int i = 0; i < c.size(); i++) {
            double[] v = c.get(i).getCoordinates();
            System.out.printf("  C%-2d : %s%n", i,
                    Arrays.toString(Arrays.copyOf(v, Math.min(3, v.length))));
        }
    }
}