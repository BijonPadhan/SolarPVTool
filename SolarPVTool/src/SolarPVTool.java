
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.geom.AffineTransform;
import java.text.DecimalFormat;

/**
 * SolarPVTool.java
 *
 * Runnable Java Swing application (single file).
 * - Inputs: Irradiance (W/m^2), Panel Area (m^2), Efficiency (%), Sunlight Hours (h/day)
 * - Outputs: Energy (Wh/day) and Energy (kWh/day)
 * - Graph: Energy (Wh/day) vs Irradiance (W/m^2). Blue line is the relation, red dot is the entered point.
 *
 * Save as SolarPVTool.java, compile & Run in NetBeans (Right-click project -> Run).
 */
public class SolarPVTool extends JFrame {

    private final JTextField tfIrr = new JTextField("1000");
    private final JTextField tfArea = new JTextField("1.6");
    private final JTextField tfEff = new JTextField("15");
    private final JTextField tfHours = new JTextField("5");

    private final JLabel lblWh = new JLabel("Energy (Wh/day): -");
    private final JLabel lblKwh = new JLabel("Energy (kWh/day): -");

    private final GraphPanel graphPanel = new GraphPanel();

    private final DecimalFormat df = new DecimalFormat("#,##0.00");

    public SolarPVTool() {
        setTitle("Solar PV System Energy Output Estimation Tool");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        left.setPreferredSize(new Dimension(360, 0));

        left.add(makeField("Irradiance (W/m²):", tfIrr));
        left.add(makeField("Panel Area (m²):", tfArea));
        left.add(makeField("Efficiency (%):", tfEff));
        left.add(makeField("Sunlight Hours (h/day):", tfHours));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCalc = new JButton("Calculate");
        JButton btnClear = new JButton("Clear");
        btnRow.add(btnCalc);
        btnRow.add(btnClear);

        left.add(Box.createVerticalStrut(8));
        left.add(btnRow);
        left.add(Box.createVerticalStrut(10));
        left.add(lblWh);
        left.add(lblKwh);
        left.add(Box.createVerticalStrut(12));

        JTextArea note = new JTextArea(
                "Notes:\n" +
                "- Efficiency as percent (e.g., 15 for 15%).\n" +
                "- Typical peak irradiance ~ 1000 W/m².\n" +
                "- Graph shows Energy (Wh) vs Irradiance; red dot = entered irradiance."
        );
        note.setEditable(false);
        note.setBackground(left.getBackground());
        note.setFont(note.getFont().deriveFont(12f));
        left.add(note);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, graphPanel);
        split.setResizeWeight(0.34);

        add(split, BorderLayout.CENTER);

        // Actions
        btnCalc.addActionListener((ActionEvent e) -> calculateAndPlot());
        btnClear.addActionListener((ActionEvent e) -> clearAll());
    }

    private JPanel makeField(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(6,6));
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(160, 24));
        field.setPreferredSize(new Dimension(140, 26));
        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private void calculateAndPlot() {
        try {
            double irr = Double.parseDouble(tfIrr.getText().trim());    // W/m^2
            double area = Double.parseDouble(tfArea.getText().trim());  // m^2
            double effPercent = Double.parseDouble(tfEff.getText().trim()); // %
            double hours = Double.parseDouble(tfHours.getText().trim()); // h/day

            if (area <= 0) {
                showError("Panel area must be > 0.");
                return;
            }
            if (irr < 0 || effPercent < 0 || hours < 0) {
                showError("Please enter non-negative values.");
                return;
            }

            double eff = effPercent / 100.0;
            double energyWh = irr * area * eff * hours;
            double energyKwh = energyWh / 1000.0;

            lblWh.setText("Energy (Wh/day): " + df.format(energyWh));
            lblKwh.setText("Energy (kWh/day): " + df.format(energyKwh));

            // Update graph
            graphPanel.updateData(irr, area, eff, hours);

        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values.");
        }
    }

    private void clearAll() {
        tfIrr.setText("");
        tfArea.setText("");
        tfEff.setText("");
        tfHours.setText("");
        lblWh.setText("Energy (Wh/day): -");
        lblKwh.setText("Energy (kWh/day): -");
        graphPanel.clearData();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Graph Panel ----------
    private static class GraphPanel extends JPanel {
        private double enteredIrr = 0;
        private double area = 0;
        private double eff = 0;
        private double hours = 0;
        private boolean hasData = false;

        GraphPanel() {
            setBackground(Color.WHITE);
        }

        void updateData(double irr, double area, double eff, double hours) {
            this.enteredIrr = Math.max(0, irr);
            this.area = area;
            this.eff = eff;
            this.hours = hours;
            this.hasData = true;
            repaint();
        }

        void clearData() {
            hasData = false;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int marginLeft = 60, marginRight = 30, marginTop = 30, marginBottom = 60;
            int plotW = w - marginLeft - marginRight;
            int plotH = h - marginTop - marginBottom;

            // axes
            g.setColor(Color.BLACK);
            int x0 = marginLeft;
            int y0 = h - marginBottom;
            int xMax = marginLeft + plotW;
            int yMin = marginTop;
            g.drawLine(x0, y0, xMax, y0); // x
            g.drawLine(x0, y0, x0, yMin); // y

            g.setFont(g.getFont().deriveFont(12f));
            g.drawString("Irradiance (W/m²)", marginLeft + plotW/2 - 40, h - 20);
            // vertical label rotated
            AffineTransform orig = g.getTransform();
            g.rotate(-Math.PI / 2);
            g.drawString("Energy (Wh/day)", -h/2 - 40, 20);
            g.setTransform(orig);

            if (!hasData) {
                g.setColor(Color.GRAY);
                g.drawString("Enter values and press Calculate to show graph", marginLeft + 20, marginTop + 30);
                return;
            }

            // Determine max irradiance for plotting (make it a bit larger so point isn't at border)
            double maxIrr = Math.max(10, enteredIrr);
            maxIrr = Math.max(maxIrr, 1000); // default scale includes typical peak
            // Compute energy values across steps
            int steps = 50;
            double[] irrVals = new double[steps + 1];
            double[] energyVals = new double[steps + 1];
            for (int i = 0; i <= steps; i++) {
                double fraction = i / (double) steps;
                double irrVal = fraction * maxIrr;
                double energy = irrVal * area * eff * hours; // Wh
                irrVals[i] = irrVal;
                energyVals[i] = energy;
            }
            // find max energy for scaling
            double maxEnergy = energyVals[energyVals.length - 1];
            if (maxEnergy <= 0) maxEnergy = 1;

            // draw grid lines and ticks
            g.setColor(new Color(230,230,230));
            int yGrid = 5;
            for (int i = 0; i <= yGrid; i++) {
                int y = marginTop + (int) ((i / (double) yGrid) * plotH);
                g.drawLine(marginLeft, y, marginLeft + plotW, y);
            }
            int xGrid = 5;
            for (int i = 0; i <= xGrid; i++) {
                int x = marginLeft + (int) ((i / (double) xGrid) * plotW);
                g.drawLine(x, marginTop, x, marginTop + plotH);
            }

            // axis ticks & labels
            g.setColor(Color.BLACK);
            for (int i = 0; i <= xGrid; i++) {
                int x = marginLeft + (int) ((i / (double) xGrid) * plotW);
                double val = i / (double) xGrid * maxIrr;
                String s = String.format("%.0f", val);
                g.drawLine(x, y0 - 4, x, y0 + 4);
                g.drawString(s, x - 12, y0 + 20);
            }
            for (int i = 0; i <= yGrid; i++) {
                int y = marginTop + (int) ((i / (double) yGrid) * plotH);
                double val = (1.0 - i / (double) yGrid) * maxEnergy;
                String s = String.format("%.0f", val);
                g.drawLine(x0 - 4, y, x0 + 4, y);
                g.drawString(s, 8, y + 4);
            }

            // plot line
            g.setColor(new Color(20,90,160)); // blue-ish
            Stroke old = g.getStroke();
            g.setStroke(new BasicStroke(2f));
            for (int i = 0; i < steps; i++) {
                int x1 = marginLeft + (int) ((irrVals[i] / maxIrr) * plotW);
                int y1 = marginTop + (int) ((1.0 - energyVals[i] / maxEnergy) * plotH);
                int x2 = marginLeft + (int) ((irrVals[i+1] / maxIrr) * plotW);
                int y2 = marginTop + (int) ((1.0 - energyVals[i+1] / maxEnergy) * plotH);
                g.drawLine(x1, y1, x2, y2);
            }
            g.setStroke(old);

            // draw entered point (use enteredIrr)
            double enteredEnergy = enteredIrr * area * eff * hours;
            int px = marginLeft + (int) ((enteredIrr / maxIrr) * plotW);
            int py = marginTop + (int) ((1.0 - enteredEnergy / maxEnergy) * plotH);
            g.setColor(Color.RED);
            g.fillOval(px - 5, py - 5, 10, 10);
            g.setColor(Color.BLACK);
            g.drawString("Entered point", px - 60, py - 10);

            // show numeric value box top-right
            g.setColor(new Color(255,255,240,230));
            int boxW = 160, boxH = 50;
            int bx = w - marginRight - boxW - 10;
            int by = marginTop + 10;
            g.fillRect(bx, by, boxW, boxH);
            g.setColor(Color.BLACK);
            g.drawRect(bx, by, boxW, boxH);
            String t1 = "Irradiance: " + String.format("%.0f W/m²", enteredIrr);
            String t2 = "Energy: " + String.format("%.2f Wh/day", enteredEnergy);
            g.drawString(t1, bx + 10, by + 18);
            g.drawString(t2, bx + 10, by + 36);
        }
    }

    // ---------- main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SolarPVTool app = new SolarPVTool();
            app.setVisible(true);
        });
    }
}
