package gui;

import javax.swing.*;
import java.awt.*;

/**
 * A flat, rounded button that looks the same on every look-and-feel.
 * (Preview2: pastel gradient fill, fully rounded "pill" ends, springy press.)
 */
public class FlatButton extends JButton {
    private final Color base;
    private float hover = 0f, press = 0f;
    private Timer t;

    public FlatButton(String text, Color base) {
        super(text);
        this.base = base;
        setForeground(Color.WHITE);
        setFont(Theme.BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 20, 10, 20));
        getModel().addChangeListener(e -> ensureTimer());
    }

    private void ensureTimer() {
        if (t == null) t = new Timer(12, e -> step());
        if (!t.isRunning()) t.start();
    }

    private void step() {
        float hT = getModel().isRollover() ? 1f : 0f;
        float pT = getModel().isPressed() ? 1f : 0f;
        hover = FX.approach(hover, hT, 0.18f);
        press = FX.approach(press, pT, 0.35f);
        if (hover == hT && press == pT) t.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int dy = Math.round(3 * press);
        if (isEnabled()) {
            // soft pastel shadow that shrinks while pressed
            g2.setColor(new Color(0x9A, 0x94, 0xB8, Math.round(60 * (1 - press))));
            g2.fillRoundRect(2, dy + 4, w - 4, h, h / 2, h / 2);
            // pill-shaped gradient fill: base -> lighter top, brightens on hover
            Color light = FX.lerp(base, Color.WHITE, 0.25f);
            Color hoverFill = FX.lerp(light, Color.WHITE, 0.35f * hover);
            GradientPaint gp = new GradientPaint(0, dy, hoverFill, 0, dy + h, FX.lerp(hoverFill, light, 0.5f));
            g2.setPaint(gp);
            g2.fillRoundRect(0, dy, w, h - 1, h / 2, h / 2);
        } else {
            // disabled: flat faded pill, no shadow
            g2.setColor(new Color(0xD8, 0xD4, 0xE8));
            g2.fillRoundRect(0, 0, w, h - 1, h / 2, h / 2);
        }
        g2.dispose();
        Graphics2D gt = (Graphics2D) g.create();
        gt.translate(0, isEnabled() ? dy : 0);
        Color oldFg = getForeground();
        if (!isEnabled()) setForeground(new Color(0x8B, 0x87, 0xA3));
        super.paintComponent(gt);
        if (!isEnabled()) setForeground(oldFg);
        gt.dispose();
    }
}
