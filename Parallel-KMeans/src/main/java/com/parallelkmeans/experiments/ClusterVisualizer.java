
package com.parallelkmeans.experiments;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansResult;
public class ClusterVisualizer {
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 700;
    private static final int PADDING = 80;
    private static final Color[] CLUSTER_COLORS = {
        Color.RED,
        Color.BLUE,
        Color.GREEN,
        Color.ORANGE,
        Color.MAGENTA,
        Color.CYAN,
        Color.PINK,
        Color.YELLOW
    };
    private BufferedImage createCanvas() {
        BufferedImage image = new BufferedImage(
                WIDTH,
                HEIGHT,
                BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, WIDTH, HEIGHT);
        graphics.dispose();
        return image;
    }
    private void drawAxes(Graphics2D graphics) {
        graphics.setColor(Color.BLACK);
        graphics.drawLine(
                PADDING,
                HEIGHT - PADDING,
                WIDTH - PADDING - 180,
                HEIGHT - PADDING
        );
        graphics.drawLine(
                PADDING,
                PADDING,
                PADDING,
                HEIGHT - PADDING
        );
        graphics.drawString("X", WIDTH / 2, HEIGHT - 25);
        graphics.drawString("Y", 25, HEIGHT / 2);
    }
    private void drawTitle(Graphics2D graphics) {
        graphics.setColor(Color.BLACK);
        graphics.setFont(
                new java.awt.Font("Arial", java.awt.Font.BOLD, 22)
        );
        String title = "K-Means Clustering Results";
        int titleWidth = graphics.getFontMetrics().stringWidth(title);
        graphics.drawString(
                title,
                (WIDTH - titleWidth) / 2,
                35
        );
    }
    private void drawLegend(
            Graphics2D graphics,
            int numberOfClusters) {
        graphics.setFont(
                new java.awt.Font("Arial", java.awt.Font.PLAIN, 14)
        );
        int startX = WIDTH - 180;
        int startY = 100;
        for (int i = 0; i < numberOfClusters; i++) {
            int y = startY + (i * 25);
            graphics.setColor(
                    CLUSTER_COLORS[i % CLUSTER_COLORS.length]
            );
            graphics.fillOval(startX, y - 10, 12, 12);
            graphics.setColor(Color.BLACK);
            graphics.drawString(
                    "Cluster " + i,
                    startX + 20,
                    y
            );
        }
        graphics.setColor(Color.BLACK);
        graphics.setStroke(new java.awt.BasicStroke(3));
        graphics.drawLine(
                startX,
                startY + numberOfClusters * 25,
                startX + 12,
                startY + numberOfClusters * 25
        );
        graphics.drawString(
                "Centroid",
                startX + 20,
                startY + numberOfClusters * 25 + 5
        );
    }
    private void drawPoints(
            Graphics2D graphics,
            List<Point> points,
            int[] assignments,
            double minX,
            double maxX,
            double minY,
            double maxY) {
        if (points.size() != assignments.length) {
            throw new IllegalArgumentException(
                    "Points and assignments must have the same size"
            );
        }
        double xRange = (maxX == minX) ? 1 : maxX - minX;
        double yRange = (maxY == minY) ? 1 : maxY - minY;
        for (int i = 0; i < points.size(); i++) {
            Point point = points.get(i);
            double x = point.getCoordinate(0);
            double y = point.getCoordinate(1);
            int pixelX = PADDING + (int) (
                    (x - minX) / xRange
                    * (WIDTH - 2 * PADDING - 180)
            );
            int pixelY = HEIGHT - PADDING - (int) (
                    (y - minY) / yRange
                    * (HEIGHT - 2 * PADDING)
            );
            int cluster = assignments[i];
            if (cluster < 0) {
                throw new IllegalArgumentException(
                        "Invalid cluster assignment"
                );
            }
            graphics.setColor(
                    CLUSTER_COLORS[
                            Math.floorMod(
                                    cluster,
                                    CLUSTER_COLORS.length
                            )
                    ]
            );
            graphics.fillOval(
                    pixelX - 5,
                    pixelY - 5,
                    10,
                    10
            );
        }
    }
    private void drawCentroids(
            Graphics2D graphics,
            List<Centroid> centroids,
            double minX,
            double maxX,
            double minY,
            double maxY) {
        double xRange = (maxX == minX) ? 1 : maxX - minX;
        double yRange = (maxY == minY) ? 1 : maxY - minY;
        for (int i = 0; i < centroids.size(); i++) {
            Centroid centroid = centroids.get(i);
            double x = centroid.getCoordinate(0);
            double y = centroid.getCoordinate(1);
            int pixelX = PADDING + (int) (
                    (x - minX) / xRange
                    * (WIDTH - 2 * PADDING - 180)
            );
            int pixelY = HEIGHT - PADDING - (int) (
                    (y - minY) / yRange
                    * (HEIGHT - 2 * PADDING)
            );
            graphics.setColor(Color.BLACK);
            graphics.setStroke(
                    new java.awt.BasicStroke(3)
            );
            graphics.drawLine(
                    pixelX - 10,
                    pixelY,
                    pixelX + 10,
                    pixelY
            );
            graphics.drawLine(
                    pixelX,
                    pixelY - 10,
                    pixelX,
                    pixelY + 10
            );
        }
    }
    private double[] calculateBounds(
            List<Point> points,
            List<Centroid> centroids) {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (Point point : points) {
            double x = point.getCoordinate(0);
            double y = point.getCoordinate(1);
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }
        for (Centroid centroid : centroids) {
            double x = centroid.getCoordinate(0);
            double y = centroid.getCoordinate(1);
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }
        return new double[] {
            minX, maxX, minY, maxY
        };
    }
    private void validateDimensions(
            List<Point> points,
            List<Centroid> centroids) {
        for (Point point : points) {
            if (point.getDimensions() < 2) {
                throw new IllegalArgumentException(
                        "Each point must have at least 2 dimensions"
                );
            }
        }
        for (Centroid centroid : centroids) {

            if (centroid.getDimensions() < 2) {
                throw new IllegalArgumentException(
                        "Each centroid must have at least 2 dimensions"
                );
            }
        }
    }
    public void saveClusterPlot(
            List<Point> points,
            KMeansResult result,
            String outputPath) throws IOException {
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Output path cannot be empty"
            );
        }
        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException(
                    "Points cannot be empty"
            );
        }
        if (result == null) {
            throw new IllegalArgumentException(
                    "KMeans result cannot be null"
            );
        }
        List<Centroid> centroids = result.getCentroids();
        int[] assignments = result.getAssignments();
        if (assignments == null) {
            throw new IllegalArgumentException(
                    "Assignments cannot be null"
            );
        }
        if (assignments.length != points.size()) {
            throw new IllegalArgumentException(
                    "Points and assignments must have the same size"
            );
        }
        if (centroids == null || centroids.isEmpty()) {
            throw new IllegalArgumentException(
                    "Centroids cannot be empty"
            );
        }
        validateDimensions(points, centroids);
        double[] bounds = calculateBounds(points, centroids);
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            drawTitle(graphics);
            drawAxes(graphics);
            drawLegend(graphics, centroids.size());
            drawPoints(
                    graphics,
                    points,
                    assignments,
                    bounds[0],
                    bounds[1],
                    bounds[2],
                    bounds[3]
            );
            drawCentroids(
                    graphics,
                    centroids,
                    bounds[0],
                    bounds[1],
                    bounds[2],
                    bounds[3]
            );
        } finally {
            graphics.dispose();
        }
        File outputFile = new File(outputPath);
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                throw new IOException(
                        "Could not create output directory"
                );
            }
        }
        boolean saved = ImageIO.write(
                image,
                "png",
                outputFile
        );
        if (!saved) {
            throw new IOException(
                    "Could not save PNG image"
            );
        }
    }
    private int convertXToPixel(
            double x,
            double minX,
            double maxX) {

        double xRange = (maxX == minX) ? 1 : maxX - minX;

        return PADDING + (int) (
                (x - minX) / xRange
                * (WIDTH - 2 * PADDING - 180)
        );
    }
    private int convertYToPixel(
            double y,
            double minY,
            double maxY) {
        double yRange = (maxY == minY) ? 1 : maxY - minY;

        return HEIGHT - PADDING - (int) (
                (y - minY) / yRange
                * (HEIGHT - 2 * PADDING)
        );
    }
    private double[] calculateHistoryBounds(
            List<List<Centroid>> history) {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (List<Centroid> snapshot : history) {
            for (Centroid centroid : snapshot) {
                double x = centroid.getCoordinate(0);
                double y = centroid.getCoordinate(1);
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
            }
        }
        return new double[] {
            minX, maxX, minY, maxY
        };
    }
    private void drawCentroidPaths(
            Graphics2D graphics,
            List<List<Centroid>> history,
            double minX,
            double maxX,
            double minY,
            double maxY) {
        int numberOfCentroids = history.get(0).size();
        graphics.setStroke(
                new java.awt.BasicStroke(2)
        );
        for (int i = 0; i < numberOfCentroids; i++) {
            Color centroidColor =
                    CLUSTER_COLORS[i % CLUSTER_COLORS.length];
            graphics.setColor(centroidColor);
            for (int j = 1; j < history.size(); j++) {
                Centroid previous = history.get(j - 1).get(i);
                Centroid current = history.get(j).get(i);
                int x1 = convertXToPixel(
                        previous.getCoordinate(0),
                        minX,
                        maxX
                );
                int y1 = convertYToPixel(
                        previous.getCoordinate(1),
                        minY,
                        maxY
                );
                int x2 = convertXToPixel(
                        current.getCoordinate(0),
                        minX,
                        maxX
                );
                int y2 = convertYToPixel(
                        current.getCoordinate(1),
                        minY,
                        maxY
                );
                graphics.drawLine(x1, y1, x2, y2);
            }
            Centroid start = history.get(0).get(i);
            int startX = convertXToPixel(
                    start.getCoordinate(0),
                    minX,
                    maxX
            );
            int startY = convertYToPixel(
                    start.getCoordinate(1),
                    minY,
                    maxY
            );
            graphics.setColor(Color.WHITE);
            graphics.fillOval(
                    startX - 7,
                    startY - 7,
                    14,
                    14
            );
            graphics.setColor(centroidColor);
            graphics.drawOval(
                    startX - 7,
                    startY - 7,
                    14,
                    14
            );
            Centroid end = history.get(
                    history.size() - 1
            ).get(i);
            int endX = convertXToPixel(
                    end.getCoordinate(0),
                    minX,
                    maxX
            );
            int endY = convertYToPixel(
                    end.getCoordinate(1),
                    minY,
                    maxY
            );
            graphics.setColor(centroidColor);
            graphics.fillOval(
                    endX - 6,
                    endY - 6,
                    12,
                    12
            );
            graphics.setColor(Color.BLACK);
            graphics.drawOval(
                    endX - 6,
                    endY - 6,
                    12,
                    12
            );
        }
        int legendX = WIDTH - 170;
        int legendY = 100;
        graphics.setFont(
                new java.awt.Font(
                        "Arial",
                        java.awt.Font.PLAIN,
                        13
                )
        );
        graphics.setColor(Color.BLACK);
        graphics.drawString(
                "Centroid Paths",
                legendX,
                legendY
        );
        for (int i = 0; i < numberOfCentroids; i++) {
            int y = legendY + 25 + (i * 22);
            graphics.setColor(
                    CLUSTER_COLORS[i % CLUSTER_COLORS.length]
            );
            graphics.drawLine(
                    legendX,
                    y,
                    legendX + 18,
                    y
            );
            graphics.setColor(Color.BLACK);
            graphics.drawString(
                    "Centroid " + i,
                    legendX + 25,
                    y + 5
            );
        }
        int markerY = legendY + 35 + (numberOfCentroids * 22);
        graphics.setColor(Color.BLACK);
        graphics.drawOval(
                legendX,
                markerY - 7,
                12,
                12
        );
        graphics.drawString(
                "Start",
                legendX + 22,
                markerY + 4
        );
        graphics.fillOval(
                legendX,
                markerY + 13,
                12,
                12
        );
        graphics.drawString(
                "Final",
                legendX + 22,
                markerY + 24
        );
    }
    private void validateHistory(List<List<Centroid>> history) {

    if (history == null || history.isEmpty()) {
        throw new IllegalArgumentException(
                "Centroid history cannot be empty"
        );
    }

    int expectedSize = history.get(0).size();

    if (expectedSize == 0) {
        throw new IllegalArgumentException(
                "History snapshots cannot be empty"
        );
    }

    for (List<Centroid> snapshot : history) {

        if (snapshot == null || snapshot.size() != expectedSize) {
            throw new IllegalArgumentException(
                    "All history snapshots must have the same number of centroids"
            );
        }

        for (Centroid centroid : snapshot) {

            if (centroid == null || centroid.getDimensions() < 2) {
                throw new IllegalArgumentException(
                        "Each centroid must have at least 2 dimensions"
                );
            }
          }
         }
       }
    public void saveCentroidMovementPlot(
            KMeansResult result,
            String outputPath) throws IOException {
        if (result == null) {
            throw new IllegalArgumentException(
                    "KMeans result cannot be null"
            );
        }
        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Output path cannot be empty"
            );
        }
        if (!result.hasHistory()) {
            throw new IllegalArgumentException(
                    "Centroid history is not available"
            );
        }
        List<List<Centroid>> history =
                result.getCentroidHistory();
                validateHistory(history);
        if (history.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two history snapshots are required"
            );
        }
        double[] bounds = calculateHistoryBounds(history);
        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();
        try {
            drawTitle(graphics);
            drawAxes(graphics);
            graphics.setColor(Color.BLACK);
            graphics.setFont(
                    new java.awt.Font(
                            "Arial",
                            java.awt.Font.BOLD,
                            18
                    )
            );
            graphics.drawString(
                    "Centroid Movement Across Iterations",
                    WIDTH / 2 - 180,
                    60
            );
            drawCentroidPaths(
                    graphics,
                    history,
                    bounds[0],
                    bounds[1],
                    bounds[2],
                    bounds[3]
            );
        } finally {
            graphics.dispose();
        }
        File outputFile = new File(outputPath);
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                throw new IOException(
                        "Could not create output directory"
                );
            }
        }
        boolean saved = ImageIO.write(
                image,
                "png",
                outputFile
        );
        if (!saved) {
            throw new IOException(
                    "Could not save PNG image"
            );
        }
    }

public void saveClusterEvolutionPlots(
        List<Point> points,
        KMeansResult result,
        String outputDirectory) throws IOException {

    if (points == null || points.isEmpty()) {
        throw new IllegalArgumentException(
                "Points cannot be empty"
        );
    }

    if (result == null) {
        throw new IllegalArgumentException(
                "KMeans result cannot be null"
        );
    }

    if (outputDirectory == null
            || outputDirectory.trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Output directory cannot be empty"
        );
    }

    if (!result.hasHistory()) {
        throw new IllegalArgumentException(
                "Cluster history is not available"
        );
    }

    List<List<Centroid>> centroidHistory =
            result.getCentroidHistory();

    List<int[]> assignmentHistory =
            result.getAssignmentHistory();

    validateHistory(centroidHistory);

    if (centroidHistory.size() != assignmentHistory.size()) {
        throw new IllegalArgumentException(
                "Centroid and assignment history sizes must match"
        );
    }

    if (centroidHistory.size() < 2) {
        throw new IllegalArgumentException(
                "At least two history snapshots are required"
        );
    }

    if (points.size() != result.getNumPoints()) {
        throw new IllegalArgumentException(
                "Points count does not match result"
        );
    }

    validateDimensions(points, centroidHistory.get(0));

    // Calculate shared bounds for all iterations.
    double minX = Double.MAX_VALUE;
    double maxX = -Double.MAX_VALUE;
    double minY = Double.MAX_VALUE;
    double maxY = -Double.MAX_VALUE;

    for (Point point : points) {
        double x = point.getCoordinate(0);
        double y = point.getCoordinate(1);

        minX = Math.min(minX, x);
        maxX = Math.max(maxX, x);
        minY = Math.min(minY, y);
        maxY = Math.max(maxY, y);
    }

    for (List<Centroid> snapshot : centroidHistory) {
        for (Centroid centroid : snapshot) {
            double x = centroid.getCoordinate(0);
            double y = centroid.getCoordinate(1);

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }
    }

    // Create output directory.
    File directory = new File(outputDirectory);

    if (!directory.exists() && !directory.mkdirs()) {
        throw new IOException(
                "Could not create evolution directory"
        );
    }

    // Draw one image for each iteration.
    for (int i = 0; i < centroidHistory.size(); i++) {

        List<Centroid> centroids = centroidHistory.get(i);
        int[] assignments = assignmentHistory.get(i);

        if (assignments.length != points.size()) {
            throw new IllegalArgumentException(
                    "Assignments must match the number of points"
            );
        }

        BufferedImage image = createCanvas();
        Graphics2D graphics = image.createGraphics();

        try {
            drawTitle(graphics);
            drawAxes(graphics);
            drawLegend(graphics, centroids.size());

            graphics.setColor(Color.BLACK);
            graphics.setFont(
                    new java.awt.Font(
                            "Arial",
                            java.awt.Font.BOLD,
                            18
                    )
            );

            graphics.drawString(
                    "Cluster Evolution - Iteration " + i,
                    WIDTH / 2 - 190,
                    65
            );

            drawPoints(
                    graphics,
                    points,
                    assignments,
                    minX,
                    maxX,
                    minY,
                    maxY
            );

            drawCentroids(
                    graphics,
                    centroids,
                    minX,
                    maxX,
                    minY,
                    maxY
            );

        } finally {
            graphics.dispose();
        }

        File outputFile = new File(
                directory,
                "iteration_" + i + ".png"
        );

        boolean saved = ImageIO.write(
                image,
                "png",
                outputFile
        );

        if (!saved) {
            throw new IOException(
                    "Could not save evolution image: "
                    + outputFile.getPath()
            );
        }
    }

    System.out.println(
            "Cluster evolution images saved: "
            + centroidHistory.size()
    );
 }

}
