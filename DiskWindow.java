import javax.swing.*;
import java.awt.*;


public class DiskWindow extends JFrame {

    private static final int MAX_REQUESTS = 12;     

    private final DiskScheduler scheduler;
    private final boolean isCScan;     

    //Input
    private final JTextField headField = new JTextField(10);
    private final JTextField trackSizeField = new JTextField("200", 10);
    private final JTextField seekRateField = new JTextField("4", 10);
    private final JTextField requestsField = new JTextField(30);
    private final JTextField alphaField = new JTextField("1", 10);
    private final JComboBox<String> directionBox = new JComboBox<>(new String[] {
            "Up (toward higher cylinders)", "Down (toward lower cylinders)" });

    //Output
    private final GraphPanel graphPanel = new GraphPanel();
    private final JTextArea outputArea = new JTextArea(3, 40);
    private final JPanel againPanel = new JPanel();  

    public DiskWindow(DiskScheduler scheduler) {
        super(scheduler.getName() + " Disk Scheduling");
        this.scheduler = scheduler;
        this.isCScan = scheduler instanceof CScanScheduler;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   

        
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
        directionBox.setEnabled(isCScan);   
        alphaField.setEnabled(isCScan);    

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

        //Put the three parts in the window 
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(top, BorderLayout.NORTH);
        add(graphPanel, BorderLayout.CENTER);

       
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

       // for the buttons
        runButton.addActionListener(e -> againPanel.setVisible(runAlgorithm()));  
        sampleButton.addActionListener(e -> loadSample());
        resetButton.addActionListener(e -> resetAll());
        yesButton.addActionListener(e -> resetAll());     
        noButton.addActionListener(e -> System.exit(0));  

        setSize(850, 650);
        setLocationRelativeTo(null);
    }

    // buttons

    private void loadSample() {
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
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // reading inputs

   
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

   
    private int[] readRequests(int trackSize) {
        String text = requestsField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Requests must not be empty.");
        }
        String[] parts = text.split("[,\\s]+");   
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
       
        double seekTime = (result.totalMovement - result.jumpMovement + alpha * result.jumpMovement) * seekRate;

        String text = "";
        text += "Total head movement: " + result.totalMovement + "\n";
        text += String.format("Seek time:           %.2f ms%n", seekTime);
        outputArea.setText(text);

        graphPanel.setData(result, trackSize);   
    }
}
