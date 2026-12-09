package ui.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Clean, rounded SaaS-style button with smooth hover/press feedback and optional icon.
 */
public class FlatButton extends JButton {
    private final Color fillColor;
    private final Color hoverColor;
    private final Color borderColor;
    private final int radius;
    private float hover = 0f, press = 0f;
    private Timer t;

    public FlatButton(String text, Color base) {
        this(text, base, FX.lerp(base, Color.WHITE, 0.14f), Color.WHITE, null, 10);
    }

    public FlatButton(String text, Color fillColor, Color hoverColor, Color textColor, Color borderColor, int radius) {
        super(text);
        this.fillColor = fillColor;
        this.hoverColor = hoverColor;
        this.borderColor = borderColor;
        this.radius = radius;
        setForeground(textColor);
        setFont(Theme.SMALL_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setIconTextGap(8);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 16, 9, 16));
        getModel().addChangeListener(e -> ensureTimer());
    }

    public static FlatButton primary(String text) {
        return new FlatButton(text, Theme.PRIMARY, Theme.PRIMARY_DARK, Color.WHITE, null, 10);
    }

    public static FlatButton accent(String text) {
        return new FlatButton(text, Theme.PRIMARY, Theme.PRIMARY_DARK, Color.WHITE, null, 10);
    }

    public static FlatButton soft(String text, Color fg, Color bg) {
        return new FlatButton(text, bg, FX.lerp(bg, fg, 0.09f), fg, null, 10);
    }

    public static FlatButton outline(String text) {
        return new FlatButton(text, Color.WHITE, Theme.BG, Theme.TEXT, Theme.BORDER_STRONG, 10);
    }

    private void ensureTimer() {
        if (t == null) t = new Timer(14, e -> step());
        if (!t.isRunning()) t.start();
    }

    private void step() {
        float hT = getModel().isRollover() ? 1f : 0f;
        float pT = getModel().isPressed() ? 1f : 0f;
        hover = FX.approach(hover, hT, 0.22f);
        press = FX.approach(press, pT, 0.35f);
        if (hover == hT && press == pT) t.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int dy = Math.round(1.5f * press);
        if (isEnabled()) {
            Color bg = FX.lerp(fillColor, hoverColor, hover);
            if (press > 0.05f) bg = FX.lerp(bg, Color.BLACK, 0.06f * press);
            g2.setColor(bg);
            g2.fillRoundRect(0, dy, w - 1, h - 2, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, dy, w - 1, h - 2, radius, radius);
            }
        } else {
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, w - 1, h - 2, radius, radius);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 2, radius, radius);
        }
        g2.dispose();

        Graphics2D gt = (Graphics2D) g.create();
        gt.translate(0, isEnabled() ? dy : 0);
        Color oldFg = getForeground();
        if (!isEnabled()) setForeground(Theme.SUBTLE);
        super.paintComponent(gt);
        if (!isEnabled()) setForeground(oldFg);
        gt.dispose();
    }
}
