package gui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;

/** Animation toolkit (demo preview only). Pure Swing timers; no business logic touched. */
class FX {
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    static float approach(float a, float b, float step) {
        if (a < b) return Math.min(b, a + step);
        if (a > b) return Math.max(b, a - step);
        return a;
    }

    static Color lerp(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Money label that eases from its current value to a new target (count-up). */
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

        /** Replays the count-up from RM 0.00 toward the current target. */
        void replay() {
            shown = 0;
            setText("RM 0.00");
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
        }

        private void step() {
            shown += (target - shown) * 0.18;
            if (Math.abs(target - shown) < 0.01) shown = target;
            setText((target < 0 ? "-RM " : "RM ") + MONEY.format(Math.abs(shown)));
            setForeground(shown < 0 ? negative : normal);
            if (shown == target) t.stop();
        }
    }

    /** Progress bar whose fill eases toward its target; label and colour set directly. */
    static class AnimatedBar extends JComponent {
        private float shown, targetFill;
        private Color barColor = Theme.GREEN;
        private Timer t;

        AnimatedBar() {
            setPreferredSize(new Dimension(100, 24));
        }

        void setTarget(int percent, Color c) {
            targetFill = Math.max(0, Math.min(100, percent)) / 100f;
            barColor = c;
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
        }

        /** Replays the eased fill from 0% toward the current target. */
        void replay() {
            shown = 0;
            if (t == null) t = new Timer(14, e -> step());
            if (!t.isRunning()) t.start();
        }

        private void step() {
            shown += (targetFill - shown) * 0.12;
            if (Math.abs(targetFill - shown) < 0.002f) shown = targetFill;
            repaint();
            if (shown == targetFill) t.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            // dark purple base bar, always
            GradientPaint base = new GradientPaint(0, 0, new Color(0x6C68B7), 0, h, new Color(0x5B5A96));
            g2.setPaint(base);
            g2.fillRoundRect(0, 0, w, h, h / 2, h / 2);
            if (shown > 0.001f) {
                // status-coloured fill (green/amber/coral) eases across the dark base
                GradientPaint gp = new GradientPaint(0, 0, FX.lerp(barColor, Color.BLACK, 0.10f),
                        0, h, FX.lerp(barColor, Color.BLACK, 0.30f));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, Math.max(h, (int) (w * shown)), h, h / 2, h / 2);
            }
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.BOLD);
            FontMetrics fm = g2.getFontMetrics();
            String s = Math.round(shown * 100) + "% of available funds used";
            g2.drawString(s, (w - fm.stringWidth(s)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Adds a border glow toward PRIMARY on hover to any rounded Theme.card() panel. */
    static void hoverGlow(JPanel card) {
        final float[] blend = {0f};
        final Timer[] holder = new Timer[1];
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateTo(1f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateTo(0f);
            }

            private void animateTo(float target) {
                if (holder[0] != null) holder[0].stop();
                holder[0] = new Timer(12, e -> {
                    blend[0] = approach(blend[0], target, 0.2f);
                    card.putClientProperty("pastel.glow", blend[0]);
                    card.repaint();
                    if (blend[0] == target) ((Timer) e.getSource()).stop();
                });
                holder[0].start();
            }
        });
    }

    /** Wraps a panel so that every switch to its tab plays a soft fade-in. */
    static class FadeWrapper extends JPanel {
        private float alpha = 0f;
        private Timer t;

        FadeWrapper(JComponent inner) {
            super(new BorderLayout());
            setOpaque(false);
            add(inner, BorderLayout.CENTER);
        }

        void fadeIn() {
            alpha = 1f;
            if (t != null) t.stop();
            t = new Timer(14, e -> {
                alpha -= 0.06f;
                if (alpha <= 0) {
                    alpha = 0;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            t.start();
        }

        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            if (alpha > 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(Theme.BG.getRed(), Theme.BG.getGreen(),
                        Theme.BG.getBlue(), (int) (235 * alpha)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        }
    }

    /** Fades a card in with a gentle upward slide (used when a tab's cards first appear).
     *  The resting Y is captured once and reused, so repeated calls can never drift,
     *  and the parent is repainted so no ghost trail is left behind. */
    static void slideUpIn(JComponent c) {
        Object old = c.getClientProperty("slide.timer");
        if (old instanceof Timer) ((Timer) old).stop();

        Integer stored = (Integer) c.getClientProperty("slide.baseY");
        if (stored == null) {
            stored = c.getY();
            c.putClientProperty("slide.baseY", stored);
        }
        final int baseY = stored;
        final Container parent = c.getParent();
        final float[] k = {0f};
        Timer t = new Timer(14, e -> {
            k[0] = approach(k[0], 1f, 0.12f);
            c.setLocation(c.getX(), baseY + Math.round((1f - k[0]) * 10));
            if (parent != null) parent.repaint();
            if (k[0] == 1f) {
                c.setLocation(c.getX(), baseY);
                if (parent != null) parent.repaint();
                ((Timer) e.getSource()).stop();
            }
        });
        c.putClientProperty("slide.timer", t);
        t.start();
    }

    /** Header banner with a slowly drifting pastel gradient. */
    static class GradientHeader extends JPanel {
        private long start = System.currentTimeMillis();

        GradientHeader() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            float phase = (System.currentTimeMillis() - start) / 1000f;
            float shift = (float) Math.sin(phase * 0.4) * w / 3;
            Color a = new Color(0x7C6FF0);
            Color b = new Color(0xA3C4F5);
            Color c2 = new Color(0xF5AFC8);
            GradientPaint gp = new GradientPaint(shift - w / 3, 0, a, w / 2 + shift, h, c2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, 0, 0);
            // second soft layer
            g2.setComposite(AlphaComposite.SrcOver.derive(0.35f));
            g2.setPaint(new GradientPaint(w, 0, b, w / 2 - shift, h, a));
            g2.fillRect(0, 0, w, h);
            g2.setComposite(AlphaComposite.SrcOver);
            g2.dispose();
        }

        /** Keeps the gradient drifting. */
        void animate() {
            new Timer(50, e -> repaint()).start();
        }
    }

    /** Rounded status chip whose colour cross-fades when the status changes. */
    static class StatusChip extends JLabel {
        private Color from = Theme.GREEN, to = Theme.GREEN;
        private float blend = 1f;
        private Timer t;

        StatusChip() {
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(Theme.BOLD);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(4, 16, 4, 16));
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
            blend = approach(blend, 1f, 0.15f);
            if (blend == 1f) t.stop();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(currentColor());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight() / 2, getHeight() / 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
