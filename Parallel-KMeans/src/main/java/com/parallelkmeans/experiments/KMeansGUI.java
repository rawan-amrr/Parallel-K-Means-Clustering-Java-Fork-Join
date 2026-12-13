
package com.parallelkmeans.experiments;

import com.parallelkmeans.data.DataGenerator;
import com.parallelkmeans.model.Point;
import com.parallelkmeans.model.Centroid;
import com.parallelkmeans.model.KMeansConfig;
import com.parallelkmeans.model.KMeansResult;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class KMeansGUI extends JFrame {

    private final ExperimentRunner runner = new ExperimentRunner();

    private final JComboBox<String> datasetBox = new JComboBox<>(new String[]{
            "Generated: 500 points",
            "Generated: 1000 points",
            "Generated: 2000 points",
            "Generated: 10000 points",
            "Generated: 100000 points",
            "Existing: visualization_dataset.csv"
    });

    private final JSpinner kSpinner =
            new JSpinner(new SpinnerNumberModel(4, 2, 8, 1));

    private final JButton runButton = new JButton("Run Comparison");
    private final JButton elbowButton = new JButton("Find Best K (Elbow)");
    private final JButton previousButton = new JButton("Previous");
    private final JButton nextButton = new JButton("Next");

    private final JLabel statusLabel =
            new JLabel("Choose dataset and K, then click Run.");

    private final JLabel resultsLabel =
            new JLabel("Results will appear here.");

    private final JLabel sequentialImage =
            new JLabel("Sequential iterations will appear here",
                    SwingConstants.CENTER);

    private final JLabel parallelImage =
            new JLabel("Parallel iterations will appear here",
                    SwingConstants.CENTER);

    private final JLabel iterationLabel =
            new JLabel("Iteration: -");

    private final JSlider iterationSlider =
            new JSlider(0, 0, 0);

    private File[] sequentialFiles = new File[0];
    private File[] parallelFiles = new File[0];

    private int currentIteration = 0;

    public KMeansGUI() {
        super("Parallel K-Means Comparison");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 12));

        controls.add(new JLabel("Dataset:"));
        controls.add(datasetBox);
        controls.add(new JLabel("K:"));
        controls.add(kSpinner);
        controls.add(runButton);
        controls.add(elbowButton);

        JPanel resultsPanel = new JPanel(new BorderLayout());
        resultsPanel.add(resultsLabel, BorderLayout.CENTER);
        resultsPanel.setBorder(
                BorderFactory.createTitledBorder("Comparison Results"));

        JPanel plotsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        plotsPanel.add(
                createPlotPanel("Sequential K-Means", sequentialImage));
        plotsPanel.add(
                createPlotPanel("Parallel K-Means", parallelImage));

        JPanel navigationPanel = new JPanel(new BorderLayout(10, 5));

        JPanel navigationButtons = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        navigationButtons.add(previousButton);
        navigationButtons.add(iterationLabel);
        navigationButtons.add(nextButton);

        navigationPanel.add(iterationSlider, BorderLayout.CENTER);
        navigationPanel.add(navigationButtons, BorderLayout.SOUTH);

        JPanel visualizationPanel = new JPanel(new BorderLayout(5, 5));
        visualizationPanel.add(plotsPanel, BorderLayout.CENTER);
        visualizationPanel.add(navigationPanel, BorderLayout.SOUTH);

        add(controls, BorderLayout.NORTH);
        add(visualizationPanel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(resultsPanel, BorderLayout.CENTER);
        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);

        runButton.addActionListener(e -> runComparison());
        elbowButton.addActionListener(e -> runElbowAnalysis());

        previousButton.addActionListener(e ->
                iterationSlider.setValue(
                        Math.max(0, iterationSlider.getValue() - 1)));

        nextButton.addActionListener(e ->
                iterationSlider.setValue(
                        Math.min(iterationSlider.getMaximum(),
                                iterationSlider.getValue() + 1)));

        iterationSlider.addChangeListener(e -> {
            currentIteration = iterationSlider.getValue();
            showCurrentIteration();
        });

        previousButton.setEnabled(false);
        nextButton.setEnabled(false);
        iterationSlider.setEnabled(false);

        setSize(1250, 850);
        setLocationRelativeTo(null);
    }

    private JPanel createPlotPanel(String title, JLabel imageLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        JScrollPane scrollPane = new JScrollPane(imageLabel);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void runComparison() {

        runButton.setEnabled(false);
        elbowButton.setEnabled(false);
        previousButton.setEnabled(false);
        nextButton.setEnabled(false);
        iterationSlider.setEnabled(false);

        statusLabel.setText("Running algorithms... Please wait.");

        String selectedDataset =
                (String) datasetBox.getSelectedItem();

        int k = (Integer) kSpinner.getValue();

        new SwingWorker<RunOutput, Void>() {

            @Override
            protected RunOutput doInBackground() throws Exception {

                List<Point> points = loadPoints(selectedDataset);
                long seed = 42L;

                List<Centroid> initialCentroids =
                        runner.initializeCentroids(points, k, seed);

                KMeansConfig config =
                        runner.createConfig(k, 100, 0.0001, seed);

                long sequentialTime =
                        runner.measureSequentialTime(
                                points, initialCentroids, config);

                long parallelTime =
                        runner.measureParallelTime(
                                points, initialCentroids, config);

                KMeansResult sequentialResult =
                        runner.getSequentialResult();

                KMeansResult parallelResult =
                        runner.getParallelResult();

                boolean sameAssignments =
                        runner.compareAssignments();

                String folderName = getFolderName(selectedDataset);

                String outputDirectory =
                        "results/gui/" + folderName + "_k" + k;

                File directory = new File(outputDirectory);

                if (!directory.exists() && !directory.mkdirs()) {
                    throw new IOException(
                            "Could not create output directory.");
                }

                runner.saveSequentialPlot(
                        points, outputDirectory + "/sequential.png");

                runner.saveParallelPlot(
                        points, outputDirectory + "/parallel.png");

                String sequentialEvolutionDirectory =
                        outputDirectory + "/sequential_iterations";

                String parallelEvolutionDirectory =
                        outputDirectory + "/parallel_iterations";

                runner.saveSequentialEvolutionPlots(
                        points, sequentialEvolutionDirectory);

                runner.saveParallelEvolutionPlots(
                        points, parallelEvolutionDirectory);

                return new RunOutput(
                        points.size(),
                        sequentialResult,
                        parallelResult,
                        sequentialTime,
                        parallelTime,
                        sameAssignments,
                        outputDirectory,
                        sequentialEvolutionDirectory,
                        parallelEvolutionDirectory
                );
            }

            @Override
            protected void done() {

                runButton.setEnabled(true);
                elbowButton.setEnabled(true);

                try {
                    RunOutput output = get();

                    double seqMs =
                            output.sequentialTime / 1_000_000.0;

                    double parMs =
                            output.parallelTime / 1_000_000.0;

                    double speedup = parMs > 0
                            ? seqMs / parMs
                            : 0;

                    resultsLabel.setText(String.format(
                            Locale.ROOT,
                            "<html><b>Dataset size:</b> %d"
                                    + "&nbsp;&nbsp; <b>K:</b> %d"
                                    + "<br><b>Sequential time:</b> %.2f ms"
                                    + "&nbsp;&nbsp; <b>Parallel time:</b> %.2f ms"
                                    + "<br><b>Sequential SSE:</b> %.2f"
                                    + "&nbsp;&nbsp; <b>Parallel SSE:</b> %.2f"
                                    + "<br><b>Sequential iterations:</b> %d"
                                    + "&nbsp;&nbsp; <b>Parallel iterations:</b> %d"
                                    + "<br><b>Speedup:</b> %.3fx"
                                    + "&nbsp;&nbsp; <b>Same assignments:</b> %s"
                                    + "</html>",
                            output.numberOfPoints,
                            (Integer) kSpinner.getValue(),
                            seqMs,
                            parMs,
                            output.sequentialResult.getSse(),
                            output.parallelResult.getSse(),
                            output.sequentialResult.getIterations(),
                            output.parallelResult.getIterations(),
                            speedup,
                            output.sameAssignments ? "Yes" : "No"
                    ));

                    sequentialFiles =
                            getIterationFiles(
                                    output.sequentialEvolutionDirectory);

                    parallelFiles =
                            getIterationFiles(
                                    output.parallelEvolutionDirectory);

                    if (sequentialFiles.length == 0
                            || parallelFiles.length == 0) {
                        throw new IOException(
                                "No iteration images were generated. "
                                        + "Check whether the results contain history.");
                    }

                    currentIteration = 0;

                    int maxIteration = Math.max(
                            sequentialFiles.length,
                            parallelFiles.length) - 1;

                    iterationSlider.setMinimum(0);
                    iterationSlider.setMaximum(maxIteration);
                    iterationSlider.setValue(0);
                    iterationSlider.setEnabled(maxIteration > 0);

                    previousButton.setEnabled(false);
                    nextButton.setEnabled(maxIteration > 0);

                    showCurrentIteration();

                    statusLabel.setText(
                            "Completed. Iteration images saved in "
                                    + output.outputDirectory);

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    statusLabel.setText(
                            "Error: " + cause.getMessage());

                    JOptionPane.showMessageDialog(
                            KMeansGUI.this,
                            cause.getMessage(),
                            "Execution Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    private void runElbowAnalysis() {

        String selectedDataset =
                (String) datasetBox.getSelectedItem();

        runButton.setEnabled(false);
        elbowButton.setEnabled(false);

        statusLabel.setText("Calculating Elbow Method... Please wait.");

        new SwingWorker<double[][], Void>() {

            @Override
            protected double[][] doInBackground() throws Exception {

                List<Point> points = loadPoints(selectedDataset);

                return runner.calculateElbow(points, 2, 8, 42L);
            }

            @Override
            protected void done() {

                runButton.setEnabled(true);
                elbowButton.setEnabled(true);

                try {
                    double[][] results = get();

                    int bestK = findElbowK(results);

                    JFrame frame = new JFrame("Elbow Method - Best K");
                    frame.setDefaultCloseOperation(
                            JFrame.DISPOSE_ON_CLOSE);

                    frame.setLayout(new BorderLayout());

                    frame.add(new ElbowChartPanel(results, bestK),
                            BorderLayout.CENTER);

                    JLabel recommendation = new JLabel(
                            "Suggested K = " + bestK,
                            SwingConstants.CENTER);

                    recommendation.setFont(
                            new Font("Arial", Font.BOLD, 18));

                    recommendation.setBorder(
                            BorderFactory.createEmptyBorder(10, 5, 10, 5));

                    frame.add(recommendation, BorderLayout.SOUTH);

                    frame.setSize(800, 550);
                    frame.setLocationRelativeTo(KMeansGUI.this);
                    frame.setVisible(true);

                    statusLabel.setText(
                            "Elbow analysis completed. Suggested K = " + bestK);

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    statusLabel.setText(
                            "Elbow Error: " + cause.getMessage());

                    JOptionPane.showMessageDialog(
                            KMeansGUI.this,
                            cause.getMessage(),
                            "Elbow Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }

        }.execute();
    }

    private int findElbowK(double[][] results) {

        if (results.length < 3) {
            return (int) results[0][0];
        }

        double x1 = results[0][0];
        double y1 = results[0][1];

        double x2 = results[results.length - 1][0];
        double y2 = results[results.length - 1][1];

        double denominator = Math.sqrt(
                Math.pow(y2 - y1, 2) + Math.pow(x2 - x1, 2));

        if (denominator == 0) {
            return (int) results[0][0];
        }

        int bestK = (int) results[0][0];
        double maxDistance = -1;

        for (int i = 1; i < results.length - 1; i++) {

            double x = results[i][0];
            double y = results[i][1];

            double distance = Math.abs(
                    (y2 - y1) * x
                            - (x2 - x1) * y
                            + x2 * y1
                            - y2 * x1
            ) / denominator;

            if (distance > maxDistance) {
                maxDistance = distance;
                bestK = (int) x;
            }
        }

        return bestK;
    }

    private File[] getIterationFiles(String directoryPath) {

        File directory = new File(directoryPath);

        File[] files = directory.listFiles(
                (dir, name) ->
                        name.matches("iteration_\\d+\\.png"));

        if (files == null) {
            return new File[0];
        }

        Arrays.sort(files,
                Comparator.comparingInt(
                        KMeansGUI::getIterationNumber));

        return files;
    }

    private static int getIterationNumber(File file) {

        String name = file.getName();

        return Integer.parseInt(
                name.substring(
                        "iteration_".length(),
                        name.length() - ".png".length()));
    }

    private void showCurrentIteration() {

        if (sequentialFiles.length == 0
                || parallelFiles.length == 0) {
            return;
        }

        int seqIndex = Math.min(
                currentIteration, sequentialFiles.length - 1);

        int parIndex = Math.min(
                currentIteration, parallelFiles.length - 1);

        showImage(sequentialImage, sequentialFiles[seqIndex]);
        showImage(parallelImage, parallelFiles[parIndex]);

        iterationLabel.setText(
                "Sequential: " + (seqIndex + 1)
                        + "/" + sequentialFiles.length
                        + "  |  Parallel: " + (parIndex + 1)
                        + "/" + parallelFiles.length);

        previousButton.setEnabled(currentIteration > 0);

        nextButton.setEnabled(
                currentIteration < iterationSlider.getMaximum());
    }

    private List<Point> loadPoints(String selectedDataset)
            throws IOException {

        if (selectedDataset.startsWith("Generated:")) {

            int numberOfPoints = Integer.parseInt(
                    selectedDataset.replaceAll("[^0-9]", ""));

            return new DataGenerator().generate(
                    numberOfPoints,
                    2,
                    4,
                    42L
            );
        }

        return runner.loadDataset(
                "data/visualization_dataset.csv");
    }

    private String getFolderName(String selectedDataset) {

        return selectedDataset
                .toLowerCase(Locale.ROOT)
                .replace(":", "")
                .replace(" ", "_")
                .replace(".csv", "");
    }

    private void showImage(JLabel label, File file) {

        ImageIcon icon = new ImageIcon(file.getAbsolutePath());

        int originalWidth = icon.getIconWidth();
        int originalHeight = icon.getIconHeight();

        if (originalWidth <= 0 || originalHeight <= 0) {
            label.setText("Could not load image.");
            label.setIcon(null);
            return;
        }

        int maxWidth = 550;
        int maxHeight = 500;

        double scale = Math.min(
                (double) maxWidth / originalWidth,
                (double) maxHeight / originalHeight
        );

        int width = Math.max(1, (int) (originalWidth * scale));
        int height = Math.max(1, (int) (originalHeight * scale));

        Image scaledImage = icon.getImage().getScaledInstance(
                width,
                height,
                Image.SCALE_SMOOTH
        );

        label.setText("");
        label.setIcon(new ImageIcon(scaledImage));
    }

    private static class ElbowChartPanel extends JPanel {

        private final double[][] results;
        private final int bestK;

        ElbowChartPanel(double[][] results, int bestK) {
            this.results = results;
            this.bestK = bestK;
            setPreferredSize(new Dimension(750, 450));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            int left = 85;
            int right = getWidth() - 40;
            int top = 45;
            int bottom = getHeight() - 75;

            double minSSE = Double.MAX_VALUE;
            double maxSSE = Double.MIN_VALUE;

            for (double[] row : results) {
                minSSE = Math.min(minSSE, row[1]);
                maxSSE = Math.max(maxSSE, row[1]);
            }

            double range = maxSSE - minSSE;
            if (range == 0) range = 1;

            g2.setColor(Color.BLACK);
            g2.drawLine(left, top, left, bottom);
            g2.drawLine(left, bottom, right, bottom);

            g2.setFont(new Font("Arial", Font.BOLD, 16));
            g2.drawString("Elbow Method - SSE vs K", left, 25);
            g2.drawString("K", (left + right) / 2, getHeight() - 20);
            g2.drawString("SSE", 15, top + 10);

            int previousX = -1;
            int previousY = -1;

            for (double[] row : results) {

                int x = left + (int) (
                        (row[0] - results[0][0])
                                / (results[results.length - 1][0]
                                - results[0][0]) * (right - left));

                int y = bottom - (int) (
                        (row[1] - minSSE) / range * (bottom - top));

                g2.setColor(Color.BLUE);

                if (previousX != -1) {
                    g2.setStroke(new BasicStroke(2));
                    g2.drawLine(previousX, previousY, x, y);
                }

                g2.fillOval(x - 5, y - 5, 10, 10);

                g2.setColor(Color.BLACK);
                g2.drawString(
                        String.valueOf((int) row[0]),
                        x - 5,
                        bottom + 20);

                if ((int) row[0] == bestK) {
                    g2.setColor(Color.RED);
                    g2.fillOval(x - 8, y - 8, 16, 16);
                    g2.drawString("Elbow", x + 10, y - 10);
                }

                previousX = x;
                previousY = y;
            }

            g2.dispose();
        }
    }

    private static class RunOutput {

        int numberOfPoints;
        KMeansResult sequentialResult;
        KMeansResult parallelResult;
        long sequentialTime;
        long parallelTime;
        boolean sameAssignments;
        String outputDirectory;
        String sequentialEvolutionDirectory;
        String parallelEvolutionDirectory;

        RunOutput(
                int numberOfPoints,
                KMeansResult sequentialResult,
                KMeansResult parallelResult,
                long sequentialTime,
                long parallelTime,
                boolean sameAssignments,
                String outputDirectory,
                String sequentialEvolutionDirectory,
                String parallelEvolutionDirectory) {

            this.numberOfPoints = numberOfPoints;
            this.sequentialResult = sequentialResult;
            this.parallelResult = parallelResult;
            this.sequentialTime = sequentialTime;
            this.parallelTime = parallelTime;
            this.sameAssignments = sameAssignments;
            this.outputDirectory = outputDirectory;
            this.sequentialEvolutionDirectory =
                    sequentialEvolutionDirectory;
            this.parallelEvolutionDirectory =
                    parallelEvolutionDirectory;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new KMeansGUI().setVisible(true));
    }
}
