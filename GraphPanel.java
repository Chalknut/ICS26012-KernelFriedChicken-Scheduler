import javax.swing.*;
import java.awt.*;


public class GraphPanel extends JPanel {

    private DiskResult result;
    private int diskSize;

    public GraphPanel() {
        setBackground(Color.WHITE);
    }

    public void setData(DiskResult result, int diskSize) {
        this.result = result;
        this.diskSize = diskSize;
        repaint();   
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);        
        if (result == null) return;    

        int points = result.path.size();
        int drawWidth = getWidth() - 80;    
        int drawHeight = getHeight() - 60;   

       
        int[] x = new int[points];
        int[] y = new int[points];
        for (int i = 0; i < points; i++) {
            x[i] = 40 + result.path.get(i) * drawWidth / Math.max(diskSize - 1, 1);
            y[i] = 30 + i * drawHeight / Math.max(points - 1, 1);
        }

        // One line through all the points
        g.setColor(Color.BLUE);
        g.drawPolyline(x, y, points);

        // A dot and the cylinder number at every point
        g.setColor(Color.BLACK);
        for (int i = 0; i < points; i++) {
            g.fillOval(x[i] - 3, y[i] - 3, 6, 6);
            g.drawString(String.valueOf(result.path.get(i)), x[i] + 6, y[i] - 4);
        }

        // Labels for the two ends of the disk
        g.drawString("Cylinder 0", 40, 15);
        g.drawString("Cylinder " + (diskSize - 1), getWidth() - 110, 15);
    }
}
