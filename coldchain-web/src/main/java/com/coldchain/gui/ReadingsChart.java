package com.coldchain.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Line chart of the sensor readings the backend returns for a shipment (temperature or humidity), with the product's permitted
 * range shaded and out-of-range points marked. Data comes only from the backend's shipment-detail model ("series" = oldest first).
 */
final class ReadingsChart extends JPanel {
    private static final Color OK_BAND = new Color(0xdcfce7), LINE = Theme.BLUE;

    private final Canvas canvas = new Canvas();
    private final JLabel summary = new JLabel(" ");
    private final JComboBox<String> metric = new JComboBox<>(new String[]{"Temperature (C)", "Humidity (%)"});
    private List<Map<String, Object>> series = List.of();
    private double minT = Double.NaN, maxT = Double.NaN, minH = Double.NaN, maxH = Double.NaN;

    ReadingsChart() {
        super(new BorderLayout(0, 6));
        JPanel top = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        top.add(new JLabel("Show:")); top.add(metric); top.add(summary);
        add(top, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        metric.addActionListener(e -> update());
    }

    /** Values of one metric over time; entries whose value is missing are dropped. */
    static List<Double> values(List<Map<String, Object>> rows, String key) {
        List<Double> v = new ArrayList<>();
        for (Map<String, Object> r : rows) { double d = Json.number(r.get(key)); if (!Double.isNaN(d)) v.add(d); }
        return v;
    }

    void setData(List<Map<String, Object>> rows, Map<String, Object> shipment) {
        series = rows;
        minT = Json.number(shipment.get("min_temp")); maxT = Json.number(shipment.get("max_temp"));
        minH = Json.number(shipment.get("min_humidity")); maxH = Json.number(shipment.get("max_humidity"));
        update();
    }

    private boolean temperature() { return metric.getSelectedIndex() == 0; }

    private void update() {
        List<Double> v = values(series, temperature() ? "temperature" : "humidity");
        if (v.isEmpty()) summary.setText("No readings recorded yet.");
        else {
            double lo = v.stream().mapToDouble(Double::doubleValue).min().getAsDouble(), hi = v.stream().mapToDouble(Double::doubleValue).max().getAsDouble();
            double min = temperature() ? minT : minH, max = temperature() ? maxT : maxH;
            long out = v.stream().filter(x -> x < min || x > max).count();
            summary.setText(v.size() + " readings, min " + fmt(lo) + ", max " + fmt(hi) + ", outside permitted range: " + out + "  (simulated data)");
        }
        canvas.repaint();
    }

    private static String fmt(double d) { return String.format(java.util.Locale.ROOT, "%.1f", d); }

    private final class Canvas extends JPanel {
        Canvas() { setBackground(Color.WHITE); setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDER)); }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(Theme.BASE);
            FontMetrics fm = g.getFontMetrics();
            List<Double> v = values(series, temperature() ? "temperature" : "humidity");
            if (v.size() < 2) {
                String msg = v.isEmpty() ? "No sensor readings for this shipment yet." : "At least two readings are needed to draw a chart.";
                g.setColor(Color.GRAY);
                g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
                g.dispose();
                return;
            }
            double min = temperature() ? minT : minH, max = temperature() ? maxT : maxH;
            double lo = v.stream().mapToDouble(Double::doubleValue).min().getAsDouble(), hi = v.stream().mapToDouble(Double::doubleValue).max().getAsDouble();
            if (!Double.isNaN(min)) lo = Math.min(lo, min);
            if (!Double.isNaN(max)) hi = Math.max(hi, max);
            double pad = Math.max((hi - lo) * 0.1, 0.5);
            lo -= pad; hi += pad;
            int left = 52, right = 16, top = 12, bottom = 34;
            int w = getWidth() - left - right, h = getHeight() - top - bottom;
            if (w <= 10 || h <= 10) { g.dispose(); return; }

            // permitted range band
            if (!Double.isNaN(min) && !Double.isNaN(max)) {
                int y1 = y(max, lo, hi, top, h), y2 = y(min, lo, hi, top, h);
                g.setColor(OK_BAND); g.fillRect(left, y1, w, y2 - y1);
            }
            // grid and y labels
            g.setColor(Theme.BORDER);
            for (int i = 0; i <= 4; i++) {
                double val = lo + (hi - lo) * i / 4;
                int yy = y(val, lo, hi, top, h);
                g.drawLine(left, yy, left + w, yy);
                g.setColor(Color.DARK_GRAY); g.drawString(fmt(val), 6, yy + fm.getAscent() / 2 - 1); g.setColor(Theme.BORDER);
            }
            g.drawRect(left, top, w, h);
            // limit lines
            g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g.setColor(Theme.RED);
            if (!Double.isNaN(max)) g.drawLine(left, y(max, lo, hi, top, h), left + w, y(max, lo, hi, top, h));
            if (!Double.isNaN(min)) g.drawLine(left, y(min, lo, hi, top, h), left + w, y(min, lo, hi, top, h));
            // data line
            g.setStroke(new BasicStroke(2f));
            g.setColor(LINE);
            int n = v.size();
            int[] xs = new int[n], ys = new int[n];
            for (int i = 0; i < n; i++) { xs[i] = left + (int) Math.round(w * (double) i / (n - 1)); ys[i] = y(v.get(i), lo, hi, top, h); }
            g.drawPolyline(xs, ys, n);
            for (int i = 0; i < n; i++) {
                boolean bad = (!Double.isNaN(min) && v.get(i) < min) || (!Double.isNaN(max) && v.get(i) > max);
                g.setColor(bad ? Theme.RED : LINE);
                g.fillOval(xs[i] - 3, ys[i] - 3, 7, 7);
            }
            // x labels: first and last reading time
            g.setColor(Color.DARK_GRAY);
            List<String> times = new ArrayList<>();
            for (Map<String, Object> r : series) if (!Double.isNaN(Json.number(r.get(temperature() ? "temperature" : "humidity")))) times.add(Json.text(r.get("recorded_at")));
            if (!times.isEmpty()) {
                String a = times.get(0), b = times.get(times.size() - 1);
                g.drawString(a, left, getHeight() - 10);
                g.drawString(b, left + w - fm.stringWidth(b), getHeight() - 10);
            }
            g.dispose();
        }

        private int y(double val, double lo, double hi, int top, int h) { return top + (int) Math.round(h * (hi - val) / (hi - lo)); }
    }
}
