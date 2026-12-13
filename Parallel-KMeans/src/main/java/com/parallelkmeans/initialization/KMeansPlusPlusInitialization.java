/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.parallelkmeans.initialization;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;

public class KMeansPlusPlusInitialization implements InitializationStrategy {

    @Override
    public List<Centroid> initialize(
            List<Point> points,
            int k,
            long seed) {

        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException(
                "Points must not be null or empty."
            );
        }

        if (k <= 0 || k > points.size()) {
            throw new IllegalArgumentException(
                "K must be positive and cannot exceed the number of points."
            );
        }

        int dimensions = points.get(0).getDimensions();

        List<Point> uniquePoints = new ArrayList<>();
        List<String> seen = new ArrayList<>();

        for (Point point : points) {

            if (point == null) {
                throw new IllegalArgumentException(
                    "Points must not contain null elements."
                );
            }

            if (point.getDimensions() != dimensions) {
                throw new IllegalArgumentException(
                    "All points must have the same dimensions."
                );
            }

            String key = Arrays.toString(point.getCoordinates());

            if (!seen.contains(key)) {
                seen.add(key);
                uniquePoints.add(point);
            }
        }

        if (k > uniquePoints.size()) {
            throw new IllegalArgumentException(
                "K cannot exceed the number of unique points."
            );
        }

        Random random = new Random(seed);

        List<Centroid> centroids = new ArrayList<>(k);

        // Step 1: Choose the first centroid randomly.
        int firstIndex = random.nextInt(uniquePoints.size());

        centroids.add(
            new Centroid(uniquePoints.get(firstIndex).getCoordinates())
        );

        // Step 2: Choose the remaining centroids.
        while (centroids.size() < k) {

            double[] distances = new double[uniquePoints.size()];
            double totalDistance = 0.0;

            // Find squared distance from each point
            // to its nearest selected centroid.
            for (int i = 0; i < uniquePoints.size(); i++) {

                Point point = uniquePoints.get(i);

                double minDistance = Double.MAX_VALUE;

                for (Centroid centroid : centroids) {

                    double distance = 0.0;

                    for (int d = 0; d < dimensions; d++) {

                        double diff =
                            point.getCoordinates()[d]
                            - centroid.getCoordinates()[d];

                        distance += diff * diff;
                    }

                    minDistance = Math.min(minDistance, distance);
                }

                distances[i] = minDistance;
                totalDistance += minDistance;
            }

            // Step 3: Select a point proportionally to D(x)^2.
            double target = random.nextDouble() * totalDistance;

            double cumulativeDistance = 0.0;
            int selectedIndex = -1;

            for (int i = 0; i < distances.length; i++) {

                cumulativeDistance += distances[i];

                if (cumulativeDistance > target) {
                    selectedIndex = i;
                    break;
                }
            }

            // Fallback for numerical edge cases.
            if (selectedIndex == -1) {
                for (int i = 0; i < distances.length; i++) {
                    if (distances[i] > 0.0) {
                        selectedIndex = i;
                        break;
                    }
                }
            }

            if (selectedIndex == -1) {
                throw new IllegalStateException(
                    "Unable to select another centroid."
                );
            }

            centroids.add(
                new Centroid(
                    uniquePoints.get(selectedIndex).getCoordinates()
                )
            );
        }

        return centroids;
    }
}
