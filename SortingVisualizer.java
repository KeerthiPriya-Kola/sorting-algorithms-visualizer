import javax.swing.*;
import java.awt.*;
import java.util.*;

public class SortingVisualizer {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SortFrame().setVisible(true));
    }
}

class SortFrame extends JFrame {
    private JTextField inputField;
    private JComboBox<String> algorithmBox;
    private JButton startButton;
    private CardLayout layout;
    private JPanel cardPanel;
    private GraphPanel graphPanel;
    private JSlider speedSlider;
    private JLabel popupLabel;
    private JPanel legendPanel;

    public SortFrame() {
        setTitle("Java Sorting Visualizer");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); layout = new CardLayout();
        cardPanel = new JPanel(layout);
        cardPanel.add(initInputPanel(), "INPUT");
        cardPanel.add(initVisualizerPanel(), "VISUALIZER");

        add(cardPanel);
    }

    private JPanel initInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 255));
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel label = new JLabel("Enter elements (comma-separated):");
        label.setFont(new Font("Arial", Font.BOLD, 16));
        inputField = new JTextField(30);

        algorithmBox = new JComboBox<>(new String[]{
                "Bubble Sort", "Selection Sort", "Insertion Sort",
                "Merge Sort", "Quick Sort", "Heap Sort", "Radix Sort"
        });
        algorithmBox.setFont(new Font("Arial", Font.PLAIN, 14));

        startButton = new JButton("Start Visualization");
        startButton.setFont(new Font("Arial", Font.BOLD, 15));
        startButton.setBackground(new Color(50, 150, 255));
        startButton.setForeground(Color.WHITE);
        startButton.addActionListener(e -> {
            String[] input = inputField.getText().split(",");
            try {
                int[] arr = Arrays.stream(input)
                                  .map(String::trim)
                                  .mapToInt(Integer::parseInt)
                                  .toArray();
                graphPanel.updateArray(arr, new HashMap<>(), new Color[arr.length]);
                popupLabel.setText("Starting " + algorithmBox.getSelectedItem() + "...");
                layout.show(cardPanel, "VISUALIZER");
                new Thread(() ->
                    SortAlgorithms.sort(arr, (String) algorithmBox.getSelectedItem(),
                        graphPanel, popupLabel, speedSlider)
                ).start();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Invalid input. Please enter integers separated by commas.");
            }
        });

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridy = 0; panel.add(label, gbc);
        gbc.gridy = 1; panel.add(inputField, gbc);
        gbc.gridy = 2; panel.add(algorithmBox, gbc);
        gbc.gridy = 3; panel.add(startButton, gbc);

        return panel;
    }

    private JPanel initVisualizerPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        graphPanel = new GraphPanel();
        speedSlider = new JSlider(1, 100, 50);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);

        JPanel controlPanel = new JPanel(new BorderLayout());
        popupLabel = new JLabel(" ", SwingConstants.CENTER);
        popupLabel.setFont(new Font("Consolas", Font.PLAIN, 14));
        popupLabel.setOpaque(true);
        popupLabel.setBackground(new Color(220, 240, 255));
        popupLabel.setBorder(BorderFactory.createLineBorder(Color.BLUE));

        JButton backButton = new JButton("Back");  backButton.addActionListener(e -> layout.show(cardPanel, "INPUT"));
        backButton.setBackground(Color.LIGHT_GRAY);

        legendPanel = new JPanel(new FlowLayout());
        legendPanel.add(colorBox(Color.RED, "Pivot/Key"));
        legendPanel.add(colorBox(Color.YELLOW, "Index/Min"));
        legendPanel.add(colorBox(Color.BLUE, "Comparing"));
        legendPanel.add(colorBox(Color.GREEN, "Sorted"));

        controlPanel.add(backButton, BorderLayout.WEST);
        controlPanel.add(speedSlider, BorderLayout.CENTER);
        controlPanel.add(legendPanel, BorderLayout.EAST);

        panel.add(graphPanel, BorderLayout.CENTER);
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(popupLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel colorBox(Color color, String label) {
        JPanel box = new JPanel();
        box.setBackground(color);
        box.setPreferredSize(new Dimension(20, 20));
        JLabel lbl = new JLabel(label);
        JPanel wrapper = new JPanel();
        wrapper.add(box);
        wrapper.add(lbl);
        return wrapper;
    }
}

class GraphPanel extends JPanel {
    private int[] array = new int[0];
    private Map<Integer, String> labels = new HashMap<>();
    private Color[] barColors = new Color[0];
    private String popupText = "";

    public void updateArray(int[] arr, Map<Integer, String> labels, Color[] colors) {
        this.array = Arrays.copyOf(arr, arr.length);
        this.labels = new HashMap<>(labels);
        this.barColors = Arrays.copyOf(colors, colors.length);
        repaint();
    }

    public void updatePopup(String text) {
        this.popupText = text;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (array == null || barColors == null) return;
        int width = getWidth(), height = getHeight();
        int max = Arrays.stream(array).max().orElse(1);
        int barWidth = Math.max(10, width / array.length - 10);
        int padding = 5;

        for (int i = 0; i < array.length; i++) {
            int barHeight = (int) ((double) array[i] / max * (height - 100));
            int x = i * (barWidth + padding);
            int y = height - barHeight - 60;
            g.setColor(barColors[i] != null ? barColors[i] : Color.GRAY);
            g.fillRect(x, y, barWidth, barHeight);
            g.setColor(Color.BLACK);
            g.drawRect(x, y, barWidth, barHeight);
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            g.drawString(String.valueOf(array[i]), x + barWidth / 4, y + barHeight / 2);
            if (labels.containsKey(i)) {
                g.setFont(new Font("Arial", Font.BOLD, 12));
                g.drawString(labels.get(i), x + barWidth / 4, y - 5);
            }
        }

        // Bottom popup
        g.setColor(new Color(220, 240, 255));
        g.fillRoundRect(10, height - 50, width - 20, 40, 15, 15);
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString(popupText, 20, height - 25);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        int lx = width - 220, ly = 20;
        g.setColor(Color.RED); g.fillRect(lx, ly, 10, 10); g.drawString("Comparing", lx+15, ly+10);
        g.setColor(Color.GREEN); g.fillRect(lx, ly+20, 10, 10); g.drawString("Sorted", lx+15, ly+30);
        g.setColor(Color.YELLOW); g.fillRect(lx, ly+40, 10, 10); g.drawString("Key/Min/Insert", lx+15, ly+50);
        g.setColor(Color.MAGENTA); g.fillRect(lx, ly+60, 10, 10); g.drawString("Pivot", lx+15, ly+70);
        g.setColor(Color.ORANGE); g.fillRect(lx, ly+80, 10, 10); g.drawString("Current Digit", lx+15, ly+90);
        g.setColor(Color.BLUE); g.fillRect(lx, ly+100, 10, 10); g.drawString("Default", lx+15, ly+110);
    }
}

class SortAlgorithms {
 public static void sort(int[] arr, String algo, GraphPanel panel, JLabel popup, JSlider slider) {
    switch (algo) {
        case "Bubble Sort": bubbleSort(arr, panel, slider); break;
        case "Selection Sort": selectionSort(arr, panel, slider); break;
        case "Insertion Sort": insertionSort(arr, panel, slider); break;
        case "Merge Sort": mergeSort(arr, panel, slider); break;
        case "Quick Sort": quickSort(arr, panel, slider); break;
        case "Heap Sort": heapSort(arr, panel, slider); break; // ✅ THIS LINE
        case "Radix Sort": radixSort(arr, panel, slider); break;
        default: popup.setText("Algorithm not implemented");
    }
}

    private static void sleep(JSlider speedSlider) {
        try {
            Thread.sleep(1001 - speedSlider.getValue() * 10L);
        } catch (InterruptedException ignored) {}
    }
 // Bubble Sort
   public static void bubbleSort(int[] arr, GraphPanel panel, JSlider slider) {
    int n = arr.length;
    Color[] colors = new Color[n];
    Map<Integer, String> labels = new HashMap<>();

    boolean[] sorted = new boolean[n]; // tracks which elements are sorted

    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - i - 1; j++) {
            Arrays.fill(colors, Color.BLUE);
            labels.clear();

            if (sorted[j]) colors[j] = Color.GREEN;
            if (sorted[j + 1]) colors[j + 1] = Color.GREEN;

            if (!sorted[j]) colors[j] = Color.RED;
            if (!sorted[j + 1]) colors[j + 1] = Color.RED;

            labels.put(j, "Comparing " + arr[j]);
            labels.put(j + 1, "Comparing " + arr[j + 1]);

            panel.updateArray(arr, labels, colors);
            panel.updatePopup("Comparing " + arr[j] + " and " + arr[j + 1]);
            sleep(slider);

            if (arr[j] > arr[j + 1]) {
                int temp = arr[j];
                arr[j] = arr[j + 1];
                arr[j + 1] = temp;
                panel.updatePopup("Swapping " + arr[j + 1] + " and " + arr[j]);
                panel.updateArray(arr, labels, colors);
                sleep(slider);
            }
        }
        // Mark the last element in this pass as sorted
        sorted[n - i - 1] = true;
        Arrays.fill(colors, Color.BLUE);
        for (int k = 0; k < n; k++) {
            if (sorted[k]) colors[k] = Color.GREEN;
        }
        panel.updateArray(arr, new HashMap<>(), colors);
    }

    // Final pass: mark all as green
    Arrays.fill(colors, Color.GREEN);
    panel.updateArray(arr, new HashMap<>(), colors);
    panel.updatePopup("Bubble Sort Complete!");
}

 // ✅ Selection Sort (already correct)
    public static void selectionSort(int[] arr, GraphPanel panel, JSlider slider) {
        int n = arr.length;
        Color[] colors = new Color[n];
        Map<Integer, String> labels = new HashMap<>();

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                Arrays.fill(colors, Color.BLUE);
                labels.clear();
                colors[minIdx] = Color.YELLOW;
                colors[j] = Color.RED;
                labels.put(minIdx, "Current Min: " + arr[minIdx]);
                labels.put(j, "Comparing: " + arr[j]);
                panel.updateArray(arr, labels, colors);
                panel.updatePopup("Comparing element at index " + j + " (" + arr[j] + ") with current min at index " + minIdx + " (" + arr[minIdx] + ")");
                sleep(slider);

                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                }
            }
            int temp = arr[minIdx];
            arr[minIdx] = arr[i];
            arr[i] = temp;
            colors[i] = Color.GREEN;
            panel.updateArray(arr, labels, colors);
            panel.updatePopup("Swapping minimum element " + arr[i] + " with element at index " + i);
            sleep(slider);
        }
        colors[n - 1] = Color.GREEN;
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Selection Sort Complete!");
    }

    // ✅ Insertion Sort (already correct)
    public static void insertionSort(int[] arr, GraphPanel panel, JSlider slider) {
        int n = arr.length;
        Color[] colors = new Color[n];
        Map<Integer, String> labels = new HashMap<>();

        for (int i = 1; i < n; i++) {
            int key = arr[i];
            int j = i - 1;

            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];

                Arrays.fill(colors, Color.BLUE);
                labels.clear();
                colors[j] = Color.RED;
                colors[j + 1] = Color.YELLOW;
                labels.put(j, "Comparing: " + arr[j]);
                labels.put(j + 1, "Shifting " + arr[j]);
                panel.updateArray(arr, labels, colors);
                panel.updatePopup("Shifting " + arr[j] + " to the right to insert " + key);
                sleep(slider);
                j--;
            }
            arr[j + 1] = key;

            colors[j + 1] = Color.GREEN;
            labels.put(j + 1, "Inserted " + key);
            panel.updateArray(arr, labels, colors);
            panel.updatePopup("Inserted " + key + " at position " + (j + 1));
            sleep(slider);
        }
        Arrays.fill(colors, Color.GREEN);
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Insertion Sort Complete!");
    }

    // ✅ Merge Sort – green immediately during placement
    public static void mergeSort(int[] arr, GraphPanel panel, JSlider slider) {
        mergeSortHelper(arr, 0, arr.length - 1, panel, slider);
        Color[] colors = new Color[arr.length];
        Arrays.fill(colors, Color.GREEN);
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Merge Sort Complete!");
    }

    private static void mergeSortHelper(int[] arr, int l, int r, GraphPanel panel, JSlider slider) {
        if (l < r) {
            int m = (l + r) / 2;
            mergeSortHelper(arr, l, m, panel, slider);
            mergeSortHelper(arr, m + 1, r, panel, slider);
            merge(arr, l, m, r, panel, slider);
        }
    }

    private static void merge(int[] arr, int l, int m, int r, GraphPanel panel, JSlider slider) {
        int n1 = m - l + 1;
        int n2 = r - m;
        int[] L = new int[n1];
        int[] R = new int[n2];
        for (int i = 0; i < n1; i++) L[i] = arr[l + i];
        for (int j = 0; j < n2; j++) R[j] = arr[m + 1 + j];

        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            arr[k] = (L[i] <= R[j]) ? L[i++] : R[j++];
            Color[] colors = new Color[arr.length];
            Arrays.fill(colors, Color.BLUE);
            colors[k] = Color.GREEN;
            panel.updateArray(arr, new HashMap<>(), colors);
            panel.updatePopup("Placed " + arr[k] + " at index " + k);
            sleep(slider);
            k++;
        }
        while (i < n1) {
            arr[k] = L[i++];
            Color[] colors = new Color[arr.length];
            Arrays.fill(colors, Color.BLUE);
            colors[k] = Color.GREEN;
            panel.updateArray(arr, new HashMap<>(), colors);
            panel.updatePopup("Placed " + arr[k] + " from left sub-array");
            sleep(slider);
            k++;
        }
        while (j < n2) {
            arr[k] = R[j++];
            Color[] colors = new Color[arr.length];
            Arrays.fill(colors, Color.BLUE);
            colors[k] = Color.GREEN;
            panel.updateArray(arr, new HashMap<>(), colors);
            panel.updatePopup("Placed " + arr[k] + " from right sub-array");
            sleep(slider);
            k++;
        }
    }

    // ✅ Quick Sort – pivot turns green immediately
    public static void quickSort(int[] arr, GraphPanel panel, JSlider slider) {
        quickSortHelper(arr, 0, arr.length - 1, panel, slider);
        Color[] colors = new Color[arr.length];
        Arrays.fill(colors, Color.GREEN);
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Quick Sort Complete!");
    }

    private static void quickSortHelper(int[] arr, int low, int high, GraphPanel panel, JSlider slider) {
        if (low < high) {
            int pi = partition(arr, low, high, panel, slider);
            quickSortHelper(arr, low, pi - 1, panel, slider);
            quickSortHelper(arr, pi + 1, high, panel, slider);
        }
    }

    private static int partition(int[] arr, int low, int high, GraphPanel panel, JSlider slider) {
        int pivot = arr[high];
        int i = low - 1;
        Color[] colors = new Color[arr.length];

        for (int j = low; j < high; j++) {
            Map<Integer, String> labels = new HashMap<>();
            Arrays.fill(colors, Color.BLUE);
            colors[high] = Color.MAGENTA;
            labels.put(high, "Pivot: " + pivot);
            colors[j] = Color.RED;
            labels.put(j, "Comparing: " + arr[j]);
            panel.updateArray(arr, labels, colors);
            panel.updatePopup("Comparing " + arr[j] + " with pivot " + pivot);
            sleep(slider);

            if (arr[j] < pivot) {
                i++;
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
                panel.updatePopup("Swapping " + arr[i] + " and " + arr[j]);
                panel.updateArray(arr, labels, colors);
                sleep(slider);
            }
        }
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        colors[i + 1] = Color.GREEN;
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Placed pivot " + pivot + " at sorted position " + (i + 1));
        sleep(slider);
        return i + 1;
    }

   public static void heapSort(int[] arr, GraphPanel panel, JSlider slider) {
    int n = arr.length;

    // Step 1: Build max heap
    for (int i = n / 2 - 1; i >= 0; i--) {
        heapify(arr, n, i, panel, slider);
    }

    // Step 2: Extract elements from heap one by one
    for (int i = n - 1; i > 0; i--) {
        int temp = arr[0];
        arr[0] = arr[i];
        arr[i] = temp;

        Color[] colors = new Color[arr.length];
        Arrays.fill(colors, Color.BLUE);
        colors[i] = Color.GREEN; // Mark the sorted element
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Placing max element " + arr[i] + " at index " + i);
        sleep(slider);

        // Heapify reduced heap
        heapify(arr, i, 0, panel, slider);
    }

    // Mark the last remaining element as sorted
    Color[] colors = new Color[arr.length];
    Arrays.fill(colors, Color.GREEN);
    panel.updateArray(arr, new HashMap<>(), colors);
    panel.updatePopup("Heap Sort Complete!");
}

private static void heapify(int[] arr, int n, int i, GraphPanel panel, JSlider slider) {
    int largest = i;
    int l = 2 * i + 1;
    int r = 2 * i + 2;

    if (l < n && arr[l] > arr[largest]) largest = l;
    if (r < n && arr[r] > arr[largest]) largest = r;

    if (largest != i) {
        int swap = arr[i];
        arr[i] = arr[largest];
        arr[largest] = swap;

        Color[] colors = new Color[arr.length];
        Arrays.fill(colors, Color.BLUE);
        colors[i] = Color.RED;
        colors[largest] = Color.YELLOW;

        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Swapping " + swap + " with " + arr[i]);
        sleep(slider);

        heapify(arr, n, largest, panel, slider);
    } else {
        // Optional: show a "no swap needed" moment
        Color[] colors = new Color[arr.length];
        Arrays.fill(colors, Color.BLUE);
        colors[i] = Color.CYAN;
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("No swap needed at index " + i);
        sleep(slider);
    }
}

    // ✅ Radix Sort – green on final digit pass
    public static void radixSort(int[] arr, GraphPanel panel, JSlider slider) {
        int max = Arrays.stream(arr).max().orElse(0);
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingSortByDigit(arr, exp, panel, slider, max);
        }
        Color[] colors = new Color[arr.length];
        Arrays.fill(colors, Color.GREEN);
        panel.updateArray(arr, new HashMap<>(), colors);
        panel.updatePopup("Radix Sort Complete!");
    }

    private static void countingSortByDigit(int[] arr, int exp, GraphPanel panel, JSlider slider, int max) {
        int n = arr.length;
        int[] output = new int[n];
        int[] count = new int[10];

        for (int value : arr) count[(value / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int digit = (arr[i] / exp) % 10;
            output[count[digit] - 1] = arr[i];
            count[digit]--;
        }
        for (int i = 0; i < n; i++) {
            arr[i] = output[i];
            Map<Integer, String> labels = new HashMap<>();
            Color[] colors = new Color[n];
            Arrays.fill(colors, Color.BLUE);
            boolean isFinal = exp * 10 > max;
            colors[i] = isFinal ? Color.GREEN : Color.ORANGE;
            labels.put(i, "Digit: " + ((arr[i] / exp) % 10));
            panel.updateArray(arr, labels, colors);
            panel.updatePopup("Placing " + arr[i] + " at index " + i + " (digit " + exp + ")");
            sleep(slider);
        }
    }
}
