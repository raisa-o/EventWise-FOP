package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;

/** Lightweight UI animation helpers. Pure Swing timers; no business logic touched. */
class FX {
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    static float approach(float a, float b, float step) {
        if (a < b) return Math.min(b, a + step);
        if (a > b) return Math.max(b, a - step);
        return a;
    }

    static Color lerp(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Money label that eases from its current value to a new target. */
    static class CountUpLabel extends JLabel {
        private double shown, target;
        private Timer t;
        private final Color normal, negative;

        CountUpLabel(Font f, Color normal, Color negative) {
            this.normal = normal;
            this.negative = negative;
            setFont(f);
            setForeground(normal);
            setText("RM 0.00");
        }

        void setTarget(double v) {
            target = v;
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
            step();
        }

        void replay() {
            shown = 0;
            setText("RM 0.00");
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
        }

        private void step() {
            shown += (target - shown) * 0.34;
            if (Math.abs(target - shown) < 0.5) shown = target;
            setText((shown < -0.005 || (target < 0 && shown == 0) ? "-RM " : "RM ") + MONEY.format(Math.abs(shown)));
            setForeground(target < 0 ? negative : normal);
            if (shown == target) t.stop();
        }
    }

    /** Clean horizontal progress bar with smooth animated fill. */
    static class AnimatedBar extends JComponent {
        private float shown, targetFill;
        private Color barColor = Theme.PRIMARY;
        private Timer t;

        AnimatedBar() {
            setPreferredSize(new Dimension(100, 10));
        }

        void setTarget(double percent, Color c) {
            targetFill = (float) Math.max(0, Math.min(100, percent)) / 100f;
            barColor = c;
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
        }

        void replay() {
            shown = 0;
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
        }

        private void step() {
            shown += (targetFill - shown) * 0.16f;
            if (Math.abs(targetFill - shown) < 0.002f) shown = targetFill;
            repaint();
            if (shown == targetFill) t.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, w, h, h, h);
            if (shown > 0.001f) {
                g2.setColor(barColor);
                int fw = Math.max(h, Math.round(w * shown));
                g2.fillRoundRect(0, 0, Math.min(w, fw), h, h, h);
            }
            g2.dispose();
        }
    }

    /** Adds a subtle indigo border highlight on hover to any Theme.card() panel. */
    static void hoverGlow(JPanel card) {
        final float[] blend = {0f};
        final Timer[] holder = new Timer[1];
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { animateTo(1f); }
            @Override public void mouseExited(MouseEvent e) { animateTo(0f); }

            private void animateTo(float target) {
                if (holder[0] != null) holder[0].stop();
                holder[0] = new Timer(14, e -> {
                    blend[0] = approach(blend[0], target, 0.25f);
                    card.putClientProperty("pastel.glow", blend[0]);
                    card.repaint();
                    if (blend[0] == target) ((Timer) e.getSource()).stop();
                });
                holder[0].start();
            }
        });
    }

    /** Status chip with cross-fade color transition. */
    static class StatusChip extends JLabel {
        private Color from = Theme.GREEN, to = Theme.GREEN;
        private float blend = 1f;
        private Timer t;

        StatusChip() {
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(Theme.SMALL_BOLD);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(4, 12, 4, 12));
        }

        void setStatus(String text, Color c) {
            if (c.equals(to) && blend == 1f) {
                setText(text);
                return;
            }
            from = currentColor();
            to = c;
            blend = 0f;
            setText(text);
            if (t == null || !t.isRunning()) {
                if (t == null) t = new Timer(14, e -> step());
                t.start();
            }
        }

        private Color currentColor() {
            return lerp(from, to, blend);
        }

        private void step() {
            blend = approach(blend, 1f, 0.18f);
            if (blend == 1f) t.stop();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(currentColor());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
