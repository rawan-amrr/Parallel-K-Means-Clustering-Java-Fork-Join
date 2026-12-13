/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author clt
 */

package com.parallelkmeans;

import com.parallelkmeans.initialization.KMeansPlusPlusInitialization;
import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KMeansPlusPlusInitializationTest {

    private final KMeansPlusPlusInitialization initializer =
            new KMeansPlusPlusInitialization();

    @Test
    void shouldReturnExactlyKCentroids() {

        List<Point> points = List.of(
            new Point(0, 0),
            new Point(1, 1),
            new Point(10, 10),
            new Point(20, 20)
        );

        List<Centroid> centroids =
                initializer.initialize(points, 2, 42);

        assertEquals(2, centroids.size());
    }

    @Test
    void shouldReturnCentroidsWithCorrectDimensions() {

        List<Point> points = List.of(
            new Point(0, 0, 0),
            new Point(10, 10, 10),
            new Point(20, 20, 20)
        );

        List<Centroid> centroids =
                initializer.initialize(points, 2, 42);

        for (Centroid centroid : centroids) {
            assertEquals(3, centroid.getDimensions());
        }
    }

    @Test
    void shouldProduceSameResultWithSameSeed() {

        List<Point> points = List.of(
            new Point(0, 0),
            new Point(5, 5),
            new Point(10, 10),
            new Point(20, 20)
        );

        List<Centroid> first =
                initializer.initialize(points, 3, 100);

        List<Centroid> second =
                initializer.initialize(points, 3, 100);

        assertEquals(first.size(), second.size());

        for (int i = 0; i < first.size(); i++) {
            assertArrayEquals(
                first.get(i).getCoordinates(),
                second.get(i).getCoordinates()
            );
        }
    }

    @Test
    void shouldRejectNullPoints() {

        assertThrows(
            IllegalArgumentException.class,
            () -> initializer.initialize(null, 2, 42)
        );
    }

    @Test
    void shouldRejectEmptyPoints() {

        assertThrows(
            IllegalArgumentException.class,
            () -> initializer.initialize(List.of(), 1, 42)
        );
    }

    @Test
    void shouldRejectInvalidK() {

        List<Point> points = List.of(
            new Point(0, 0),
            new Point(10, 10)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> initializer.initialize(points, 0, 42)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> initializer.initialize(points, 3, 42)
        );
    }

    @Test
    void shouldRejectKGreaterThanUniquePoints() {

        List<Point> points = List.of(
            new Point(1, 1),
            new Point(1, 1),
            new Point(2, 2)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> initializer.initialize(points, 3, 42)
        );
    }

    @Test
    void shouldRejectDifferentDimensions() {

        List<Point> points = List.of(
            new Point(1, 2),
            new Point(3, 4, 5)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> initializer.initialize(points, 1, 42)
        );
    }

    @Test
    void shouldNotSelectDuplicateCentroids() {

        List<Point> points = List.of(
            new Point(0, 0),
            new Point(10, 10),
            new Point(20, 20),
            new Point(30, 30)
        );

        List<Centroid> centroids =
                initializer.initialize(points, 4, 42);

        for (int i = 0; i < centroids.size(); i++) {
            for (int j = i + 1; j < centroids.size(); j++) {
                assertFalse(
                    Arrays.equals(
                        centroids.get(i).getCoordinates(),
                        centroids.get(j).getCoordinates()
                    )
                );
            }
        }
    }
}
