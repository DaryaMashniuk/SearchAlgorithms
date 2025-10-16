package bsu.mmf;

import bsu.mmf.sorts.BoseNelsonSort;
import bsu.mmf.sorts.BubbleSort;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ui.ApplicationFrame;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Random;

public class SortExperiment extends ApplicationFrame {

  public SortExperiment(String title) {
    super(title);

    DefaultCategoryDataset datasetTime = runExperimentTime();
    DefaultCategoryDataset datasetMemory = runExperimentMemory();

    JFreeChart chartTime = ChartFactory.createLineChart(
            "Зависимость времени сортировки от размера массива",
            "Размер массива (n)",
            "Время (сек)",
            datasetTime
    );

    JFreeChart chartMemory = ChartFactory.createLineChart(
            "Зависимость памяти сортировки от размера массива",
            "Размер массива (n)",
            "Память (байты)",
            datasetMemory
    );

    ChartPanel panelTime = new ChartPanel(chartTime);
    ChartPanel panelMemory = new ChartPanel(chartMemory);

    panelTime.setPreferredSize(new Dimension(800, 400));
    panelMemory.setPreferredSize(new Dimension(800, 400));

    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new GridLayout(2, 1));
    mainPanel.add(panelTime);
    mainPanel.add(panelMemory);

    setContentPane(mainPanel);
  }

  private DefaultCategoryDataset runExperimentTime() {
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    Random rand = new Random();

    int[] sizes = {100, 200, 400, 800, 1600, 3200};
    int repeats = 10;

    for (int n : sizes) {
      double totalBubble = 0;
      double totalBose = 0;

      for (int r = 0; r < repeats; r++) {
        int[] arr = rand.ints(n, 1, 10000).toArray();

        int[] copy1 = arr.clone();
        long start = System.nanoTime();
        BubbleSort.sort(copy1);
        long end = System.nanoTime();
        totalBubble += (end - start);

        int[] copy2 = arr.clone();
        start = System.nanoTime();
        BoseNelsonSort.sort(copy2);
        end = System.nanoTime();
        totalBose += (end - start);
      }

      double avgBubble = (totalBubble / repeats) / 1e9;
      double avgBose = (totalBose / repeats) / 1e9;

      dataset.addValue(avgBubble, "Bubble Sort", String.valueOf(n));
      dataset.addValue(avgBose, "Bose–Nelson Sort", String.valueOf(n));

      System.out.printf("n = %d | Bubble = %.6f c | Bose–Nelson = %.6f c%n",
              n, avgBubble, avgBose);
    }

    return dataset;
  }

  private DefaultCategoryDataset runExperimentMemory() {
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    Random rand = new Random();
    int[] sizes = {100, 200, 400, 800, 1600, 3200};

    for (int n : sizes) {
      int[] arr = rand.ints(n, 1, 10000).toArray();

      long usedBubble = measureMemoryUsage(() -> BubbleSort.sort(arr.clone()), 3, 10);
      long usedBose = measureMemoryUsage(() -> BoseNelsonSort.sort(arr.clone()), 3, 10);

      dataset.addValue(usedBubble, "Bubble Sort", String.valueOf(n));
      dataset.addValue(usedBose, "Bose–Nelson Sort", String.valueOf(n));

      System.out.printf("n = %d | Bubble = %d байт | Bose–Nelson = %d байт%n",
              n, usedBubble, usedBose);
    }

    return dataset;
  }

  private long measureMemoryUsage(Runnable action, int warmups, int repeats) {

    for (int i = 0; i < warmups; i++) {
      action.run();
    }

    Runtime runtime = Runtime.getRuntime();
    long[] values = new long[repeats];

    for (int i = 0; i < repeats; i++) {
      System.gc();
      try {
        Thread.sleep(100);
      } catch (InterruptedException ignored) {}

      long before = runtime.totalMemory() - runtime.freeMemory();

      action.run();

      System.gc();
      try {
        Thread.sleep(100);
      } catch (InterruptedException ignored) {}

      long after = runtime.totalMemory() - runtime.freeMemory();
      long used = Math.max(after - before, 0);
      values[i] = used;
    }

    Arrays.sort(values);
    return values[values.length / 2];
  }

  public static void main(String[] args) {
    SortExperiment demo = new SortExperiment("Эксперимент: сортировки Bubble и Bose–Nelson");
    demo.pack();
    demo.setVisible(true);
  }
}
