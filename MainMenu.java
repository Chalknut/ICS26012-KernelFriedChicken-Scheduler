import javax.swing.*;
import java.awt.*;


public class MainMenu extends JFrame {

    static final String GROUP = "Kernel Fried Chicken";
    static final String MEMBERS = "Adan\nDayrit\nDiaz A\nDumandan";

    public MainMenu() {
        super("CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);   
        setLayout(new GridLayout(0, 1, 8, 8));     

        JButton cpuFcfsButton = new JButton("FCFS");
        JButton cpuPriorityButton = new JButton("Priority (Preemptive)");
        JButton cscanButton = new JButton("C-SCAN");
        JButton diskFcfsButton = new JButton("FCFS");
        JButton aboutButton = new JButton("About");
        JButton exitButton = new JButton("Exit");

        add(new JLabel("CPU Scheduling", SwingConstants.CENTER));
        add(cpuFcfsButton);
        add(cpuPriorityButton);
        add(new JLabel("Disk Scheduling", SwingConstants.CENTER));
        add(cscanButton);
        add(diskFcfsButton);
        add(aboutButton);
        add(exitButton);

        cpuFcfsButton.addActionListener(e -> new CpuWindow(new FcfsCpuScheduler()).setVisible(true));
        cpuPriorityButton.addActionListener(e -> new CpuWindow(new PriorityPreemptiveScheduler()).setVisible(true));
        cscanButton.addActionListener(e -> new DiskWindow(new CScanScheduler()).setVisible(true));
        diskFcfsButton.addActionListener(e -> new DiskWindow(new FcfsDiskScheduler()).setVisible(true));
        aboutButton.addActionListener(e -> JOptionPane.showMessageDialog(this,
                GROUP + "\n\nMembers:\n" + MEMBERS, "About", JOptionPane.INFORMATION_MESSAGE));
        exitButton.addActionListener(e -> System.exit(0));

        setSize(350, 450);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
