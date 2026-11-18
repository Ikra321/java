import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Window extends JFrame {

    private final int maxValue;
    private final BarPanel barPanel;
    private final JLabel lblStart = new JLabel("Начало: —");
    private final JLabel lblEnd = new JLabel("Конец: —");
    private final JLabel lblPure = new JLabel("Чистое время: —");
    private AtomicLong delayTracker;

    public Window(String title, int x, int y, int maxValue) {
        super(title);
        this.maxValue = Math.max(1, maxValue);
        this.barPanel = new BarPanel();

        setSize(420, 420);
        setLocation(x, y);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        add(barPanel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(3, 1));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        infoPanel.add(lblStart);
        infoPanel.add(lblEnd);
        infoPanel.add(lblPure);
        add(infoPanel, BorderLayout.SOUTH);
    }

    public void setDelayTracker(AtomicLong delayTracker) {
        this.delayTracker = delayTracker;
    }

    public void setValues(int[] snapshot) {
        int[] copy = Arrays.copyOf(snapshot, snapshot.length);
        SwingUtilities.invokeLater(() -> {
            barPanel.values = copy;
            barPanel.repaint();
        });
    }

    public void step(int[] current, int delayMs) throws InterruptedException {
        setValues(current);
        long before = System.nanoTime();
        Thread.sleep(delayMs);
        long after = System.nanoTime();
        if (delayTracker != null) {
            delayTracker.addAndGet(after - before);
        }
    }

    public void setStats(String start, String end, double pureMs) {
        SwingUtilities.invokeLater(() -> {
            lblStart.setText("Начало: " + start);
            lblEnd.setText("Конец: " + end);
            lblPure.setText(String.format("Чистое время: %.2f мс", pureMs));
        });
    }

    private class BarPanel extends JPanel {

        private int[] values = new int[0];

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (values.length == 0) {
                return;
            }

            int panelW = getWidth();
            int panelH = getHeight();
            double barWidth = (double) panelW / values.length;

            g.setColor(new Color(70, 130, 220));
            for (int i = 0; i < values.length; i++) {
                double normalizedHeight = ((double) values[i] / maxValue) * panelH;
                int barH = Math.max(1, (int) Math.round(normalizedHeight));
                int x = (int) Math.round(i * barWidth);
                int w = Math.max(1, (int) Math.round((i + 1) * barWidth) - x - 1);
                int y = panelH - barH;
                g.fillRect(x, y, w, barH);
            }
        }
    }
}