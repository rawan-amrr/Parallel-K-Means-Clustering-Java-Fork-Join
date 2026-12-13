package com.parallelkmeans.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class KMeansResult {

    private final List<Centroid> centroids;
    private final int[] assignments;
    private final int iterations;
    private final double sse;

    private final long totalTimeNanos;
    private final List<Long> iterationTimesNanos;

    private final List<List<Centroid>> centroidHistory;
    private final List<int[]> assignmentHistory;

    // Constructor without timing or history.
    public KMeansResult(
            List<Centroid> centroids,
            int[] assignments,
            int iterations,
            double sse) {

        this(
            centroids,
            assignments,
            iterations,
            sse,
            0L,
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList()
        );
    }

    // Constructor with history only.
    public KMeansResult(
            List<Centroid> centroids,
            int[] assignments,
            int iterations,
            double sse,
            List<List<Centroid>> centroidHistory,
            List<int[]> assignmentHistory) {

        this(
            centroids,
            assignments,
            iterations,
            sse,
            0L,
            Collections.emptyList(),
            centroidHistory,
            assignmentHistory
        );
    }

    // Constructor with timing only.
    public KMeansResult(
            List<Centroid> centroids,
            int[] assignments,
            int iterations,
            double sse,
            long totalTimeNanos,
            List<Long> iterationTimesNanos) {

        this(
            centroids,
            assignments,
            iterations,
            sse,
            totalTimeNanos,
            iterationTimesNanos,
            Collections.emptyList(),
            Collections.emptyList()
        );
    }

    // Constructor with timing and history.
    public KMeansResult(
            List<Centroid> centroids,
            int[] assignments,
            int iterations,
            double sse,
            long totalTimeNanos,
            List<Long> iterationTimesNanos,
            List<List<Centroid>> centroidHistory,
            List<int[]> assignmentHistory) {

        if (centroids == null || centroids.isEmpty()) {
            throw new IllegalArgumentException(
                "Centroids cannot be null or empty.");
        }

        if (assignments == null) {
            throw new IllegalArgumentException(
                "Assignments cannot be null.");
        }

        if (iterations < 0) {
            throw new IllegalArgumentException(
                "Iterations cannot be negative.");
        }

        if (sse < 0 || !Double.isFinite(sse)) {
            throw new IllegalArgumentException(
                "SSE must be finite and non-negative.");
        }

        if (totalTimeNanos < 0) {
            throw new IllegalArgumentException(
                "Total time cannot be negative.");
        }

        if (iterationTimesNanos == null) {
            throw new IllegalArgumentException(
                "Iteration times cannot be null.");
        }

        // Timing is optional, but if provided it must match
        // the number of completed iterations.
        if (!iterationTimesNanos.isEmpty()
                && iterationTimesNanos.size() != iterations) {
            throw new IllegalArgumentException(
                "Iteration times must be empty or contain one entry per iteration.");
        }

        for (Long time : iterationTimesNanos) {
            if (time == null || time < 0) {
                throw new IllegalArgumentException(
                    "Iteration times must be non-negative.");
            }
        }

        if (centroidHistory == null || assignmentHistory == null) {
            throw new IllegalArgumentException(
                "History collections cannot be null.");
        }

        validateAssignments(assignments, centroids.size());

        this.centroids = copyCentroids(centroids);
        this.assignments = assignments.clone();
        this.iterations = iterations;
        this.sse = sse;
        this.totalTimeNanos = totalTimeNanos;
        this.iterationTimesNanos = List.copyOf(iterationTimesNanos);

        // History is optional.
        if (centroidHistory.isEmpty() && assignmentHistory.isEmpty()) {

            this.centroidHistory = Collections.emptyList();
            this.assignmentHistory = Collections.emptyList();

        } else {

            if (centroidHistory.size() != assignmentHistory.size()) {
                throw new IllegalArgumentException(
                    "Centroid and assignment history sizes must match.");
            }

            if (centroidHistory.size() != iterations + 1) {
                throw new IllegalArgumentException(
                    "History must contain iterations + 1 snapshots.");
            }

            this.centroidHistory = copyHistory(centroidHistory);

            this.assignmentHistory = copyAssignmentHistory(
                assignmentHistory,
                assignments.length,
                centroids.size()
            );
        }
    }

    // ---------- Core Results ----------

    public List<Centroid> getCentroids() {
        return copyCentroids(centroids);
    }

    public int[] getAssignments() {
        return assignments.clone();
    }

    public int getIterations() {
        return iterations;
    }

    public double getSse() {
        return sse;
    }

    public int getK() {
        return centroids.size();
    }

    public int getNumPoints() {
        return assignments.length;
    }

    // ---------- Timing ----------

    public boolean hasTiming() {
        return totalTimeNanos > 0 || !iterationTimesNanos.isEmpty();
    }

    public long getTotalTimeNanos() {
        return totalTimeNanos;
    }

    public double getTotalTimeMillis() {
        return totalTimeNanos / 1_000_000.0;
    }

    public List<Long> getIterationTimesNanos() {
        return iterationTimesNanos;
    }

    /**
     * Returns the average iteration time in milliseconds.
     * Uses measured iteration times when available.
     * Otherwise, estimates the average from total execution time.
     */
    public double getAverageIterationMillis() {

        if (!iterationTimesNanos.isEmpty()) {
            return iterationTimesNanos.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0.0) / 1_000_000.0;
        }

        if (hasTiming() && iterations > 0) {
            return totalTimeNanos / 1_000_000.0 / iterations;
        }

        return 0.0;
    }

    // ---------- History ----------

    public List<List<Centroid>> getCentroidHistory() {
        return copyHistory(centroidHistory);
    }

    public List<int[]> getAssignmentHistory() {
        return copyAssignmentHistory(
            assignmentHistory,
            assignments.length,
            centroids.size()
        );
    }

    public boolean hasHistory() {
        return !centroidHistory.isEmpty();
    }

    // ---------- Helper Methods ----------

    private List<List<Centroid>> copyHistory(
            List<List<Centroid>> source) {

        if (source.isEmpty()) {
            return Collections.emptyList();
        }

        List<List<Centroid>> historyCopies = new ArrayList<>();

        int expectedDimensions = centroids.get(0).getDimensions();

        for (List<Centroid> snapshot : source) {

            if (snapshot == null || snapshot.size() != centroids.size()) {
                throw new IllegalArgumentException(
                    "Each history snapshot must contain all centroids.");
            }

            List<Centroid> copiedSnapshot = copyCentroids(snapshot);

            for (Centroid centroid : copiedSnapshot) {
                if (centroid.getDimensions() != expectedDimensions) {
                    throw new IllegalArgumentException(
                        "History centroids must have consistent dimensions.");
                }
            }

            historyCopies.add(copiedSnapshot);
        }

        return Collections.unmodifiableList(historyCopies);
    }

    private List<int[]> copyAssignmentHistory(
            List<int[]> source,
            int expectedLength,
            int numberOfClusters) {

        List<int[]> historyCopies = new ArrayList<>();

        for (int[] snapshot : source) {

            if (snapshot == null || snapshot.length != expectedLength) {
                throw new IllegalArgumentException(
                    "Each assignment snapshot must match the number of points.");
            }

            validateAssignments(snapshot, numberOfClusters);
            historyCopies.add(snapshot.clone());
        }

        return Collections.unmodifiableList(historyCopies);
    }

    private void validateAssignments(
            int[] values,
            int numberOfClusters) {

        for (int assignment : values) {

            if (assignment < 0 || assignment >= numberOfClusters) {
                throw new IllegalArgumentException(
                    "Assignment contains an invalid cluster index.");
            }
        }
    }

    private List<Centroid> copyCentroids(List<Centroid> source) {

        if (source == null || source.isEmpty()) {
            throw new IllegalArgumentException(
                "Centroids cannot be null or empty.");
        }

        List<Centroid> copies = new ArrayList<>();

        int expectedDimensions = -1;

        for (Centroid centroid : source) {

            if (centroid == null) {
                throw new IllegalArgumentException(
                    "Centroid list cannot contain null elements.");
            }

            double[] coordinates = centroid.getCoordinates();

            if (coordinates == null || coordinates.length == 0) {
                throw new IllegalArgumentException(
                    "Centroid coordinates cannot be null or empty.");
            }

            if (expectedDimensions == -1) {
                expectedDimensions = coordinates.length;
            } else if (coordinates.length != expectedDimensions) {
                throw new IllegalArgumentException(
                    "All centroids must have the same dimensions.");
            }

            copies.add(new Centroid(coordinates.clone()));
        }

        return Collections.unmodifiableList(copies);
    }

    @Override
    public String toString() {
        return "KMeansResult{"
                + "k=" + getK()
                + ", points=" + getNumPoints()
                + ", iterations=" + iterations
                + ", sse=" + sse
                + ", totalMs=" + getTotalTimeMillis()
                + '}';
    }
}