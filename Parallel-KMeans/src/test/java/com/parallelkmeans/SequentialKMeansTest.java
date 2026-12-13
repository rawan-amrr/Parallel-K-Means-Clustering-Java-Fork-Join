package com.parallelkmeans;
import com.parallelkmeans.algorithm.SequentialKMeans;
import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.model.KMeansResult;
import com.parallelkmeans.distance.EuclideanDistance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SequentialKMeansTest {

    private final SequentialKMeans kMeans = new SequentialKMeans();
    private final EuclideanDistance distance = new EuclideanDistance();

   
    @Test
    void testBasicClustering() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(1, 2),
                new Point(10, 10),
                new Point(10, 11)
        );

        List<Centroid> centroids = List.of(
                new Centroid(1, 1),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertArrayEquals(
                new int[]{0, 0, 1, 1},
                result.getAssignments()
        );

        assertEquals(2, result.getIterations());
        assertEquals(1.0, result.getSse(), 0.0001);
    }

    // 2. Test centroid calculation
    @Test
    void testCentroidsCalculation() {

        List<Point> points = List.of(
                new Point(2, 4),
                new Point(4, 6),
                new Point(10, 12),
                new Point(12, 14)
        );

        List<Centroid> centroids = List.of(
                new Centroid(2, 4),
                new Centroid(10, 12)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertArrayEquals(
                new double[]{3, 5},
                result.getCentroids().get(0).getCoordinates(),
                0.0001
        );

        assertArrayEquals(
                new double[]{11, 13},
                result.getCentroids().get(1).getCoordinates(),
                0.0001
        );
    }

    // 3. Test point assignments
    @Test
    void testPointAssignments() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(2, 2),
                new Point(10, 10),
                new Point(11, 11)
        );

        List<Centroid> centroids = List.of(
                new Centroid(1, 1),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertArrayEquals(
                new int[]{0, 0, 1, 1},
                result.getAssignments()
        );
    }

    // 4. Test convergence
    @Test
    void testConvergence() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(3, 3),
                new Point(9, 9),
                new Point(11, 11)
        );

        List<Centroid> centroids = List.of(
                new Centroid(2, 2),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertEquals(1, result.getIterations());
    }

  
    @Test
    void testMaxIterations() {

        List<Point> points = List.of(
                new Point(0, 0),
                new Point(2, 0),
                new Point(3, 0),
                new Point(10, 0)
        );

        List<Centroid> centroids = List.of(
                new Centroid(0, 0),
                new Centroid(4, 0)
        );

        KMeansConfig config = new KMeansConfig(2, 2, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertEquals(2, result.getIterations());
    }

    @Test
    void testSSECalculation() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(3, 3),
                new Point(9, 9),
                new Point(11, 11)
        );

        List<Centroid> centroids = List.of(
                new Centroid(2, 2),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertEquals(8.0, result.getSse(), 0.0001);
    }

  
    @Test
    void testHistoryRecordingEnabled() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(1, 2),
                new Point(10, 10),
                new Point(10, 11)
        );

        List<Centroid> centroids = List.of(
                new Centroid(1, 1),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(
                2, 100, 0.0, 42, true
        );

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertTrue(result.hasHistory());

        assertEquals(
                result.getIterations() + 1,
                result.getCentroidHistory().size()
        );

        assertEquals(
                result.getIterations() + 1,
                result.getAssignmentHistory().size()
        );
    }

    @Test
    void testHistoryRecordingDisabled() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(10, 10)
        );

        List<Centroid> centroids = List.of(
                new Centroid(1, 1),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(
                2, 100, 0.0, 42, false
        );

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertFalse(result.hasHistory());
    }

   
    @Test
    void testEmptyCluster() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(2, 2)
        );

        List<Centroid> centroids = List.of(
                new Centroid(0, 0),
                new Centroid(100, 100)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        KMeansResult result = kMeans.fit(
                points, centroids, config, distance
        );

        assertArrayEquals(
                new double[]{100, 100},
                result.getCentroids().get(1).getCoordinates(),
                0.0001
        );
    }

  
    @Test
    void testInitialCentroidsAreNotModified() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(2, 2),
                new Point(10, 10),
                new Point(11, 11)
        );

        List<Centroid> centroids = List.of(
                new Centroid(0, 0),
                new Centroid(12, 12)
        );

        double[] firstBefore = centroids.get(0).getCoordinates();
        double[] secondBefore = centroids.get(1).getCoordinates();

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        kMeans.fit(points, centroids, config, distance);

        assertArrayEquals(
                firstBefore,
                centroids.get(0).getCoordinates()
        );

        assertArrayEquals(
                secondBefore,
                centroids.get(1).getCoordinates()
        );
    }

   
    @Test
    void testEmptyPointsList() {

        List<Point> points = List.of();

        List<Centroid> centroids = List.of(
                new Centroid(1, 1),
                new Centroid(10, 10)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        assertThrows(
                IllegalArgumentException.class,
                () -> kMeans.fit(points, centroids, config, distance)
        );
    }


    @Test
    void testInvalidNumberOfCentroids() {

        List<Point> points = List.of(
                new Point(1, 1),
                new Point(10, 10)
        );

        List<Centroid> centroids = List.of(
                new Centroid(1, 1)
        );

        KMeansConfig config = new KMeansConfig(2, 100, 0.0, 42);

        assertThrows(IllegalArgumentException.class,() -> kMeans.fit(points, centroids, config, distance));
    }
    @Test
void testKEqualsOne() {

    List<Point> points = List.of(
            new Point(0, 0),
            new Point(2, 0),
            new Point(4, 0)
    );

    List<Centroid> initialCentroids = List.of(
            new Centroid(0, 0)
    );

    KMeansConfig config = new KMeansConfig(1, 100, 0.0, 42);

    SequentialKMeans kMeans = new SequentialKMeans();

    KMeansResult result = kMeans.fit(
            points,
            initialCentroids,
            config,
            new EuclideanDistance()
    );

    assertEquals(1, result.getCentroids().size());

    assertEquals(2.0,result.getCentroids().get(0).getCoordinate(0), 0.0001);

    assertEquals(0.0,result.getCentroids().get(0).getCoordinate(1), 0.0001);

    assertArrayEquals(new int[]{0, 0, 0}, result.getAssignments());

    assertEquals(8.0, result.getSse(), 0.0001);
}
@Test
void testKEqualsThree() {

    List<Point> points = List.of(
            new Point(0, 0),
            new Point(1, 0),
            new Point(10, 0),
            new Point(11, 0),
            new Point(20, 0),
            new Point(21, 0)
    );

    List<Centroid> initialCentroids = List.of(
            new Centroid(0, 0),
            new Centroid(10, 0),
            new Centroid(20, 0)
    );

    KMeansConfig config = new KMeansConfig(3, 100, 0.0, 42);

    SequentialKMeans kMeans = new SequentialKMeans();

    KMeansResult result = kMeans.fit(
            points,
            initialCentroids,
            config,
            new EuclideanDistance()
    );

    assertEquals(3, result.getCentroids().size());

    assertEquals(0.5,
            result.getCentroids().get(0).getCoordinate(0), 0.0001);

    assertEquals(10.5,
            result.getCentroids().get(1).getCoordinate(0), 0.0001);

    assertEquals(20.5,
            result.getCentroids().get(2).getCoordinate(0), 0.0001);

    assertArrayEquals(
            new int[]{0, 0, 1, 1, 2, 2},
            result.getAssignments()
    );

    assertEquals(1.5, result.getSse(), 0.0001);
}
}
