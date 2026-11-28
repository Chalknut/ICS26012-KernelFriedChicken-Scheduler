import javax.swing.*;
import java.awt.*;

/** The one disk screen. It works for any DiskScheduler (FCFS, C-SCAN). */
public class DiskWindow extends JFrame {

    private static final int MAX_REQUESTS = 12;     // the sample output PDF says max of 12 requests

    private final DiskScheduler scheduler;
    private final boolean isCScan;     // direction and alpha are only used by C-SCAN

    // Input
    private final JTextField headField = new JTextField(10);
    private final JTextField trackSizeField = new JTextField("200", 10);
    private final JTextField seekRateField = new JTextField("4", 10);
    private final JTextField requestsField = new JTextField(30);
    private final JTextField alphaField = new JTextField("1", 10);
    private final JComboBox<String> directionBox = new JComboBox<>(new String[] {
            "Up (toward higher cylinders)", "Down (toward lower cylinders)" });

    // Output
    private final GraphPanel graphPanel = new GraphPanel();
    private final JTextArea outputArea = new JTextArea(3, 40);
    private final JPanel againPanel = new JPanel();   // "Input again (Y/N)?" bar, shown after a run

    public DiskWindow(DiskScheduler scheduler) {
        super(scheduler.getName() + " Disk Scheduling");
        this.scheduler = scheduler;
        this.isCScan = scheduler instanceof CScanScheduler;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   // closes this window only, not the menu

        // ----- Input form (top) -----
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Input current position:"));
        form.add(headField);
        form.add(new JLabel("Input track size:"));
        form.add(trackSizeField);
        form.add(new JLabel("Input seek rate (ms per cylinder):"));
        form.add(seekRateField);
        form.add(new JLabel("Input requests (max " + MAX_REQUESTS + ", example: 98, 183, 37):"));
        form.add(requestsField);
        form.add(new JLabel("Initial direction:"));
        form.add(directionBox);
        form.add(new JLabel("Input alpha:"));
        form.add(alphaField);
        directionBox.setEnabled(isCScan);   // FCFS does not use a direction
        alphaField.setEnabled(isCScan);     // FCFS has no return jump

        JButton runButton = new JButton("Run");
        JButton sampleButton = new JButton("Load Sample Data");
        JButton resetButton = new JButton("Reset / Clear");
        JPanel buttons = new JPanel();
        buttons.add(runButton);
        buttons.add(sampleButton);
        buttons.add(resetButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        // ----- Put the three parts in the window -----
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(top, BorderLayout.NORTH);
        add(graphPanel, BorderLayout.CENTER);

        // The "Input again (Y/N)?" bar sits under the answer, so the result stays visible.
        JButton yesButton = new JButton("Y");
        JButton noButton = new JButton("N");
        againPanel.add(new JLabel("Input again (Y/N)?"));
        againPanel.add(yesButton);
        againPanel.add(noButton);
        againPanel.setVisible(false);

        JPanel south = new JPanel(new BorderLayout());
        south.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        south.add(againPanel, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        // ----- What each button does -----
        runButton.addActionListener(e -> againPanel.setVisible(runAlgorithm()));   // good run: ask Input again?
        sampleButton.addActionListener(e -> loadSample());
        resetButton.addActionListener(e -> resetAll());
        yesButton.addActionListener(e -> resetAll());      // Y = repeat input
        noButton.addActionListener(e -> System.exit(0));   // N = exit program

        setSize(850, 650);
        setLocationRelativeTo(null);
    }

    // ---------- Buttons ----------

    private void loadSample() {
        // TODO: replace with the facilitator's practice problem (the spec asks for it)
        requestsField.setText("98, 183, 37, 122, 14, 124, 65, 67");
        headField.setText("73");
        trackSizeField.setText("200");
        seekRateField.setText("4");
        alphaField.setText("1");
        directionBox.setSelectedIndex(0);
    }

    private void resetAll() {
        requestsField.setText("");
        headField.setText("");
        trackSizeField.setText("200");
        seekRateField.setText("4");
        alphaField.setText("1");
        directionBox.setSelectedIndex(0);
        outputArea.setText("");
        graphPanel.setData(null, 0);
        againPanel.setVisible(false);
    }

    /** Reads the input, runs the algorithm, shows the answer. Returns false if the input was bad. */
    private boolean runAlgorithm() {
        try {
            int trackSize = readNumber(trackSizeField, "Track size");
            if (trackSize < 1 || trackSize > 100000) {
                throw new IllegalArgumentException("Track size must be between 1 and 100000.");
            }
            int head = readNumber(headField, "Current position");
            if (head < 0 || head >= trackSize) {
                throw new IllegalArgumentException(
                        "Current position must be between 0 and " + (trackSize - 1) + ".");
            }
            double seekRate = readDecimal(seekRateField, "Seek rate");
            int[] requests = readRequests(trackSize);
            double alpha = isCScan ? readDecimal(alphaField, "Alpha") : 1;
            boolean movingUp = directionBox.getSelectedIndex() == 0;

            DiskResult result = scheduler.schedule(requests, head, trackSize, movingUp);
            showResult(result, trackSize, seekRate, alpha);
            return true;

        } catch (IllegalArgumentException ex) {
            // Bad input: show a message instead of crashing.
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ---------- Reading the input ----------

    /** Reads one whole number from a text box, or throws an error with a clear message. */
    private int readNumber(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty.");
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number (you typed \"" + text + "\").");
        }
    }

    /** Reads one number (decimals allowed, not negative) from a text box. */
    private double readDecimal(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty.");
        }
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a number (you typed \"" + text + "\").");
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new IllegalArgumentException(name + " must be 0 or more.");
        }
        return value;
    }

    /** Reads the request queue ("98, 183 37") into an array and checks every number. */
    private int[] readRequests(int trackSize) {
        String text = requestsField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Requests must not be empty.");
        }
        String[] parts = text.split("[,\\s]+");   // split at commas and/or spaces
        if (parts.length > MAX_REQUESTS) {
            throw new IllegalArgumentException("At most " + MAX_REQUESTS + " requests are allowed (you typed "
                    + parts.length + ").");
        }
        int[] requests = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                requests[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("\"" + parts[i] + "\" is not a whole number.");
            }
            if (requests[i] < 0 || requests[i] >= trackSize) {
                throw new IllegalArgumentException("Request " + requests[i]
                        + " is out of range (0 to " + (trackSize - 1) + ").");
            }
        }
        return requests;
    }

    // ---------- Showing the result ----------

    private void showResult(DiskResult result, int trackSize, double seekRate, double alpha) {
        // Seek time = every cylinder moved x seek rate (the C-SCAN return jump is weighted by alpha)
        double seekTime = (result.totalMovement - result.jumpMovement + alpha * result.jumpMovement) * seekRate;

        String text = "";
        text += "Total head movement: " + result.totalMovement + "\n";
        text += String.format("Seek time:           %.2f ms%n", seekTime);
        outputArea.setText(text);

        graphPanel.setData(result, trackSize);   // the mapping (head path)
    }
}
