package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

import utilities.GradeDistribution;

/**
 * Small chart of a course's final grades for the dashboard cards:
 * a bar for each 10-point range, a bell curve (normal fit) over the bars,
 * and a dashed line at the class average. Hovering a bar shows its count.
 */
public class GradeDistributionChart extends JPanel {

    // Bars use the dashboard's blue. Text and lines use gray inks, never the bar color.
    private static final Color BAR_COLOR = Color.decode("#315E9E");
    private static final Color PRIMARY_INK = Color.decode("#191919");
    private static final Color SECONDARY_INK = Color.decode("#666666");
    private static final Color AXIS_COLOR = Color.decode("#C2C2C2");

    private static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 12);
    private static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 11);

    private final GradeDistribution distribution;

    // Where each range's column was drawn, so hovering it can show its count
    private Rectangle[] rangeAreas = new Rectangle[0];

    GradeDistributionChart(GradeDistribution distribution) {
        this.distribution = distribution;
        setOpaque(false);
        setPreferredSize(new Dimension(280, 130));
        // Turns on tooltips for this panel; getToolTipText(MouseEvent) picks the text
        setToolTipText(getSummary());
    }

    // Tooltip: the hovered bar's count, or a summary of the whole class
    @Override
    public String getToolTipText(MouseEvent event) {
        int[] counts = distribution.getRangeCounts();
        for (int i = 0; i < rangeAreas.length && i < counts.length; i++) {
            if (rangeAreas[i].contains(event.getPoint())) {
                return getRangeLabel(i) + ": " + counts[i] + (counts[i] == 1 ? " student" : " students");
            }
        }
        return getSummary();
    }

    String getSummary() {
        if (distribution.getCount() == 0) {
            return "No grades yet";
        }
        return String.format("<html>%d students with grades<br>"
                + "Average %.1f%%, highest %.1f%%, lowest %.1f%%<br>"
                + "Line: bell curve (normal fit)</html>",
                distribution.getCount(), distribution.getAverage(),
                distribution.getHighest(), distribution.getLowest());
    }

    // e.g. "80-89%", or "90-100%" for the last range
    String getRangeLabel(int index) {
        int low = (int) (distribution.getRangeStart() + index * GradeDistribution.RANGE_WIDTH);
        boolean last = index == distribution.getRangeCount() - 1;
        int high = last ? 100 : low + (int) GradeDistribution.RANGE_WIDTH - 1;
        return low + "-" + high + "%";
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Title on the left
        g.setFont(TITLE_FONT);
        FontMetrics titleMetrics = g.getFontMetrics();
        g.setColor(SECONDARY_INK);
        g.drawString("Grade Distribution", 0, titleMetrics.getAscent());

        if (distribution.getCount() == 0) {
            rangeAreas = new Rectangle[0];
            g.setFont(SMALL_FONT);
            String message = "No grades yet";
            int messageWidth = g.getFontMetrics().stringWidth(message);
            g.drawString(message, (width - messageWidth) / 2, height / 2);
            g.dispose();
            return;
        }

        g.setFont(SMALL_FONT);
        FontMetrics smallMetrics = g.getFontMetrics();
        boolean hasCurve = distribution.getStandardDeviation() > 0;

        // Legend for the curve on the right of the title row (the bars and average are labeled directly)
        if (hasCurve) {
            String legend = "bell curve";
            int legendX = width - smallMetrics.stringWidth(legend);
            int legendY = titleMetrics.getAscent();
            g.setColor(SECONDARY_INK);
            g.drawString(legend, legendX, legendY);
            g.setColor(PRIMARY_INK);
            g.setStroke(new BasicStroke(2f));
            int swatchY = legendY - smallMetrics.getAscent() / 2 + 1;
            g.draw(new Line2D.Double(legendX - 20, swatchY, legendX - 5, swatchY));
        }

        // Plot area: room above for the average label, below for the axis labels
        int labelHalf = smallMetrics.stringWidth("100%") / 2;
        int plotLeft = smallMetrics.stringWidth("50") / 2 + 1;
        int plotRight = width - labelHalf - 1;
        int plotTop = titleMetrics.getHeight() + smallMetrics.getHeight() + 8;
        int plotBottom = height - smallMetrics.getHeight() - 2;
        if (plotRight <= plotLeft || plotBottom <= plotTop) {
            g.dispose();
            return;
        }

        double start = distribution.getRangeStart();
        double pixelsPerPoint = (plotRight - plotLeft) / (100.0 - start);
        int[] counts = distribution.getRangeCounts();

        // Vertical scale: fit the tallest bar or the top of the curve, whichever is higher
        double tallest = 0;
        for (int count : counts) {
            tallest = Math.max(tallest, count);
        }
        if (hasCurve) {
            tallest = Math.max(tallest, distribution.getCurveHeight(distribution.getAverage()));
        }
        double pixelsPerStudent = (plotBottom - plotTop) / tallest;

        // Bars: 2px gap between neighbours, rounded tops, flat on the baseline
        rangeAreas = new Rectangle[counts.length];
        g.setColor(BAR_COLOR);
        Graphics2D bars = (Graphics2D) g.create();
        bars.clipRect(0, 0, width, plotBottom);
        for (int i = 0; i < counts.length; i++) {
            double left = plotLeft + i * GradeDistribution.RANGE_WIDTH * pixelsPerPoint + 1;
            double right = plotLeft + (i + 1) * GradeDistribution.RANGE_WIDTH * pixelsPerPoint - 1;
            rangeAreas[i] = new Rectangle((int) left, plotTop, (int) (right - left), plotBottom - plotTop);

            if (counts[i] > 0) {
                double barHeight = counts[i] * pixelsPerStudent;
                // Drawn 4px past the baseline and clipped, so only the top corners are round
                bars.fill(new RoundRectangle2D.Double(left, plotBottom - barHeight, right - left, barHeight + 4, 8, 8));
            }
        }
        bars.dispose();

        // Baseline
        g.setColor(AXIS_COLOR);
        g.setStroke(new BasicStroke(1f));
        g.draw(new Line2D.Double(plotLeft, plotBottom, plotRight, plotBottom));

        // Class average: dashed line over the bars, with its name and number at the top
        double average = Math.min(100.0, distribution.getAverage());
        double averageX = plotLeft + (average - start) * pixelsPerPoint;
        g.setColor(SECONDARY_INK);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] { 6f, 4f }, 0f));
        g.draw(new Line2D.Double(averageX, plotTop - 4, averageX, plotBottom));

        String averageLabel = String.format("Avg %.1f%%", distribution.getAverage());
        int averageLabelWidth = smallMetrics.stringWidth(averageLabel);
        int averageLabelX = (int) averageX + 4;
        if (averageLabelX + averageLabelWidth > width) {
            // Not enough room on the right, so put it on the left of the line
            averageLabelX = (int) averageX - 4 - averageLabelWidth;
        }
        g.drawString(averageLabel, averageLabelX, plotTop - 7);

        // Bell curve on top: 2px line
        if (hasCurve) {
            Path2D.Double curve = new Path2D.Double();
            for (int x = plotLeft; x <= plotRight; x += 2) {
                double grade = start + (x - plotLeft) / pixelsPerPoint;
                double y = plotBottom - distribution.getCurveHeight(grade) * pixelsPerStudent;
                if (x == plotLeft) {
                    curve.moveTo(x, y);
                } else {
                    curve.lineTo(x, y);
                }
            }
            g.setColor(PRIMARY_INK);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(curve);
        }

        // Axis labels at each range edge (every other one if they'd be crowded).
        // Counted down from 100% so 100% is always labeled.
        g.setColor(SECONDARY_INK);
        int step = counts.length > 6 ? 2 : 1;
        int labelY = plotBottom + smallMetrics.getAscent() + 2;
        for (int i = counts.length; i >= 0; i -= step) {
            int value = (int) (start + i * GradeDistribution.RANGE_WIDTH);
            String label = value == 100 ? "100%" : String.valueOf(value);
            double x = plotLeft + i * GradeDistribution.RANGE_WIDTH * pixelsPerPoint;
            g.drawString(label, (int) (x - smallMetrics.stringWidth(label) / 2.0), labelY);
        }

        g.dispose();
    }
}
