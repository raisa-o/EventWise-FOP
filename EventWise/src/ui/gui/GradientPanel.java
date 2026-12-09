package ui.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel painted with a soft diagonal gradient (light purple to warm beige)
 * that serves as the app's content canvas behind the white cards.
 */
public class GradientPanel extends JPanel {
    public GradientPanel() {
        this(new FlowLayout());
    }

    public GradientPanel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(
                0, 0, Theme.PRIMARY_SOFT,
                getWidth(), getHeight(), Theme.BG);
        g2.setPaint(gp);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
