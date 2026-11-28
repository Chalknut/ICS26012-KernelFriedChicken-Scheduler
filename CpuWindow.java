import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CpuWindow extends JFrame {

    private static final int MIN_PROCESSES = 2;    
    private static final int MAX_PROCESSES = 10;
    private static final int MAX_VALUE = 10000;    

    private final CpuScheduler scheduler;
    private final boolean usePriority;

    // Input
    private final JTextField countField = new JTextField("3", 4);
    private final JTextField idleField = new JTextField("0", 4);  
    private final DefaultTableModel inputModel;
    private final JTable inputTable;

    // Output
    private final GanttPanel ganttPanel = new GanttPanel();
    private final DefaultTableModel resultModel;
    private final JTextArea summaryArea = new JTextArea(5, 40);
    private final JPanel againPanel = new JPanel();  

    public CpuWindow(CpuScheduler scheduler) {
        super(scheduler.getName() + " CPU Scheduling");
        this.scheduler = scheduler;
        this.usePriority = scheduler.usesPriority();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);  

        
        String[] inCols = usePriority
                ? new String[] { "Process ID", "Arrival Time", "Burst Time", "Priority Number" }
                : new String[] { "Process ID", "Arrival Time", "Burst Time" };
        inputModel = new DefaultTableModel(inCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return true;       
            }
        };
        inputTable = new JTable(inputModel);
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JButton setButton = new JButton("Set");
        JButton runButton = new JButton("Run");
        JButton sampleButton = new JButton("Load Sample Data");
        JButton resetButton = new JButton("Reset / Clear");

        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        countRow.add(new JLabel("Input no. of processes [" + MIN_PROCESSES + "-" + MAX_PROCESSES + "]:"));
        countRow.add(countField);
        countRow.add(setButton);
        countRow.add(runButton);
        countRow.add(sampleButton);
        countRow.add(resetButton);

        JPanel idleRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        idleRow.add(new JLabel("Idle time after each process finishes (ms, 0 = none):"));
        idleRow.add(idleField);

        JPanel inputRows = new JPanel(new GridLayout(2, 1));
        inputRows.add(countRow);
        inputRows.add(idleRow);

        JScrollPane inputScroll = new JScrollPane(inputTable);
        inputScroll.setPreferredSize(new Dimension(600, 150));

        JPanel top = new JPanel(new BorderLayout());
        top.add(inputRows, BorderLayout.NORTH);
        top.add(inputScroll, BorderLayout.CENTER);

        //output for gantt chart
        String[] outCols = usePriority
                ? new String[] { "Process ID", "Arrival Time", "Burst Time", "Priority Number",
                                 "Completion Time", "Turn Around Time", "Waiting Time" }
                : new String[] { "Process ID", "Arrival Time", "Burst Time",
                                 "Completion Time", "Turn Around Time", "Waiting Time" };
        resultModel = new DefaultTableModel(outCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton yesButton = new JButton("Y");
        JButton noButton = new JButton("N");
        againPanel.add(new JLabel("Input again (Y/N)?"));
        againPanel.add(yesButton);
        againPanel.add(noButton);
        againPanel.setVisible(false);

        JPanel summary = new JPanel(new BorderLayout());
        summary.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        summary.add(againPanel, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(new JScrollPane(new JTable(resultModel)), BorderLayout.CENTER);
        bottom.add(summary, BorderLayout.SOUTH);

        JPanel middle = new JPanel(new BorderLayout());
        middle.add(ganttPanel, BorderLayout.NORTH);   // fixed height
        middle.add(bottom, BorderLayout.CENTER);      // takes the rest

        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);

        //each button
        setButton.addActionListener(e -> setRows());
        runButton.addActionListener(e -> againPanel.setVisible(runAlgorithm()));   
        sampleButton.addActionListener(e -> loadSample());
        resetButton.addActionListener(e -> resetAll());
        yesButton.addActionListener(e -> resetAll());    
        noButton.addActionListener(e -> dispose());  

        setRowCount(3);
        setSize(900, 700);
        setLocationRelativeTo(null);
    }

    //buttons

    private void setRows() {
        try {
            setRowCount(readCount());
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void loadSample() {
        int[][] sample = {     
                { 0, 8, 3 }, { 1, 4, 1 }, { 2, 2, 4 }, { 3, 1, 2 }, { 20, 3, 1 } };
        countField.setText(String.valueOf(sample.length));
        setRowCount(sample.length);
        for (int i = 0; i < sample.length; i++) {
            inputModel.setValueAt("P" + (i + 1), i, 0);
            inputModel.setValueAt(sample[i][0], i, 1);
            inputModel.setValueAt(sample[i][1], i, 2);
            if (usePriority) inputModel.setValueAt(sample[i][2], i, 3);
        }
    }

    private void resetAll() {
        countField.setText("3");
        idleField.setText("0");
        inputModel.setRowCount(0); 
        setRowCount(3);
        resultModel.setRowCount(0);
        summaryArea.setText("");
        ganttPanel.setData(null);
        againPanel.setVisible(false);
    }

  
    private boolean runAlgorithm() {
        try {
            List<CpuProcess> processes = readProcesses();
            int idleTime = readIdleTime();
            showResult(scheduler.schedule(processes, idleTime));
            return true;
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());      // bad input: show a message instead of crashing
            return false;
        }
    }

    //reading the input
    
    private int readCount() {
        String text = countField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Number of processes must not be empty.");
        }
        int n;
        try {
            n = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Number of processes must be a whole number (you typed \"" + text + "\").");
        }
        if (n < MIN_PROCESSES || n > MAX_PROCESSES) {
            throw new IllegalArgumentException("Number of processes must be between "
                    + MIN_PROCESSES + " and " + MAX_PROCESSES + ".");
        }
        return n;
    }

    //for the idle time
    private int readIdleTime() {
        String text = idleField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Idle time must not be empty (type 0 for no idle time).");
        }
        int idle;
        try {
            idle = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Idle time must be a whole number (you typed \"" + text + "\").");
        }
        if (idle < 0) {
            throw new IllegalArgumentException("Idle time must be 0 or more.");
        }
        if (idle > MAX_VALUE) {
            throw new IllegalArgumentException("Idle time must be " + MAX_VALUE + " or less.");
        }
        return idle;
    }

    //sets the number of table rows and numbers the process ID column.
    private void setRowCount(int n) {
        inputModel.setRowCount(n);
        for (int i = 0; i < n; i++) {
            if (inputModel.getValueAt(i, 0) == null) {      
                inputModel.setValueAt("P" + (i + 1), i, 0);
            }
        }
    }

    private List<CpuProcess> readProcesses() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();   // save the cell being typed in
        }
        int n = inputModel.getRowCount();
        if (n < MIN_PROCESSES) {
            throw new IllegalArgumentException("Please set the number of processes first ("
                    + MIN_PROCESSES + "-" + MAX_PROCESSES + ").");
        }
        List<CpuProcess> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String pid = readName(i, list);
            int arrival = readCell(i, 1, pid + " arrival time", 0);
            int burst = readCell(i, 2, pid + " burst time", 1);
            int priority = usePriority ? readCell(i, 3, pid + " priority number", 0) : 0;
            list.add(new CpuProcess(i + 1, pid, arrival, burst, priority));
        }
        return list;
    }

   
    private String readName(int row, List<CpuProcess> before) {
        Object value = inputModel.getValueAt(row, 0);
        String name = value == null ? "" : value.toString().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Row " + (row + 1) + ": Process ID must not be empty.");
        }
        if (name.length() > 12) {
            throw new IllegalArgumentException("Process ID \"" + name + "\" is too long (12 characters at most).");
        }
        for (CpuProcess p : before) {
            if (p.name.equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("Process ID \"" + name + "\" is used twice. Each ID must be different.");
            }
        }
        return name;
    }

    // reads one whole number from the table
    private int readCell(int row, int col, String name, int min) {
        Object value = inputModel.getValueAt(row, col);
        String text = value == null ? "" : value.toString().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty.");
        }
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number (you typed \"" + text + "\").");
        }
        if (number < min) {
            throw new IllegalArgumentException(name + " must be " + min + " or more.");
        }
        if (number > MAX_VALUE) {
            throw new IllegalArgumentException(name + " must be " + MAX_VALUE + " or less.");
        }
        return number;
    }

    //to show result

    private void showResult(CpuResult result) {
        ganttPanel.setData(result);

        resultModel.setRowCount(0);
        for (CpuProcess p : result.processes) {
            if (usePriority) {
                resultModel.addRow(new Object[] { p.name, p.arrival, p.burst, p.priority,
                        p.completion, p.turnaround(), p.waiting() });
            } else {
                resultModel.addRow(new Object[] { p.name, p.arrival, p.burst,
                        p.completion, p.turnaround(), p.waiting() });
            }
        }

        String text = "";
        text += String.format("Avg. Completion Time:  %.2f ms%n", result.avgCompletion());
        text += String.format("Avg. Turn Around Time: %.2f ms%n", result.avgTurnaround());
        text += String.format("Avg. Waiting Time:     %.2f ms%n", result.avgWaiting());
        text += String.format("CPU Utilization:       %.2f %%%n", result.utilization());
        text += String.format("Throughput:            %.4f processes/ms%n", result.throughput());
        summaryArea.setText(text);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }
}
