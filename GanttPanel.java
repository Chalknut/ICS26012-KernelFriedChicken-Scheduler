import javax.swing.*;
import java.awt.*;

public class GanttPanel extends JPanel {

    public GanttPanel() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        setPreferredSize(new Dimension(600, 90));
    }

    /** Clears the old chart and builds a new one */
    public void setData(CpuResult result) {
        removeAll();
        if (result != null && !result.gantt.isEmpty()) {
            GridBagConstraints c = new GridBagConstraints();
            c.fill = GridBagConstraints.HORIZONTAL;
            int column = 0;

            for (int[] s : result.gantt) {
                String name = (s[0] == CpuResult.IDLE) ? "Idle" : "P" + s[0];
                c.gridx = column;
                c.weightx = s[2] - s[1];          

                JLabel box = new JLabel(name, SwingConstants.CENTER);
                box.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                box.setPreferredSize(new Dimension(1, 30));
                c.gridy = 0;
                add(box, c);                      

                c.gridy = 1;
                add(new JLabel(String.valueOf(s[1])), c);   
                column++;
            }

            // the final end time at the right
            int end = result.gantt.get(result.gantt.size() - 1)[2];
            c.gridx = column;
            c.gridy = 1;
            c.weightx = 0;
            add(new JLabel(String.valueOf(end)), c);
        }
        revalidate();
        repaint();
    }
}
