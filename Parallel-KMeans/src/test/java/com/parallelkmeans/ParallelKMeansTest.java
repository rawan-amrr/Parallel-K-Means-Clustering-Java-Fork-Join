package com.parallelkmeans;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.parallelkmeans.algorithm.ParallelKMeans;
import com.parallelkmeans.algorithm.SequentialKMeans;
import com.parallelkmeans.distance.DistanceMetric;
import com.parallelkmeans.distance.EuclideanDistance;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.model.KMeansResult;
import com.parallelkmeans.model.ParallelConfig;
import com.parallelkmeans.model.Point;

public class ParallelKMeansTest {

    private final DistanceMetric metric = new EuclideanDistance();

   
    @Test
    void smallDatasetGivesExpectedResult() {
        List<Point> points = List.of(
                new Point(1, 1), new Point(1, 3),
                new Point(9, 9), new Point(9, 7));
        List<Centroid> start = List.of(new Centroid(1, 1), new Centroid(9, 9));
        KMeansConfig config = new KMeansConfig(2, 100, 0.001, 42L);

        
        KMeansResult result = new ParallelKMeans(new ParallelConfig(2, 1))
                .fit(points, start, config, metric);

        assertArrayEquals(new int[] {0, 0, 1, 1}, result.getAssignments());
        assertArrayEquals(new double[] {1, 2},
                result.getCentroids().get(0).getCoordinates(), 1e-9);
        assertArrayEquals(new double[] {9, 8},
                result.getCentroids().get(1).getCoordinates(), 1e-9);
        assertEquals(4.0, result.getSse(), 1e-9);
        assertEquals(2, result.getIterations());
    }

    @Test
    void emptyClusterKeepsItsCentroid() {
        List<Point> points = List.of(
                new Point(1, 1), new Point(2, 2), new Point(3, 3));
        List<Centroid> start = List.of(new Centroid(1, 1), new Centroid(100, 100));
        KMeansConfig config = new KMeansConfig(2, 100, 0.001, 42L);

        KMeansResult result = new ParallelKMeans(new ParallelConfig(2, 1))
                .fit(points, start, config, metric);

        assertArrayEquals(new int[] {0, 0, 0}, result.getAssignments());
        assertArrayEquals(new double[] {100, 100},
                result.getCentroids().get(1).getCoordinates(), 1e-9);
    }

   
    @Test
    void parallelMatchesSequentialOnLargeDataset() {
        Random random = new Random(42);
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            points.add(new Point(random.nextDouble() * 100, random.nextDouble() * 100));
        }

        int k = 4;
        List<Centroid> start = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            start.add(new Centroid(points.get(i).getCoordinates()));
        }
        KMeansConfig config = new KMeansConfig(k, 100, 0.001, 42L);

        KMeansResult expected = new SequentialKMeans()
                .fit(points, start, config, metric);

        for (int threads : new int[] {1, 2, 4, 0}) {
            KMeansResult actual = new ParallelKMeans(new ParallelConfig(threads, 100))
                    .fit(points, start, config, metric);

            assertArrayEquals(expected.getAssignments(), actual.getAssignments());
            assertEquals(expected.getIterations(), actual.getIterations());
            assertEquals(expected.getSse(), actual.getSse(), 1e-6);
            for (int c = 0; c < k; c++) {
                assertArrayEquals(
                        expected.getCentroids().get(c).getCoordinates(),
                        actual.getCentroids().get(c).getCoordinates(),
                        1e-9);
            }
        }
    }

    
    @Test
    void wrongNumberOfCentroidsIsRejected() {
        List<Point> points = List.of(new Point(1, 1), new Point(2, 2));
        List<Centroid> start = List.of(new Centroid(1, 1), new Centroid(2, 2));
        KMeansConfig config = new KMeansConfig(3, 100, 0.001, 42L);
        ParallelKMeans kmeans = new ParallelKMeans(new ParallelConfig(2, 1));

        assertThrows(IllegalArgumentException.class,
                () -> kmeans.fit(points, start, config, metric));
    }
}
