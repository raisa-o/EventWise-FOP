package ui.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Crisp vector icons drawn with Graphics2D so they look sharp across every OS and L&F.
 */
public final class Icons {
    public enum Kind {
        LOGO,
        SIDEBAR_COLLAPSE,
        SIDEBAR_EXPAND,
        DASHBOARD,
        EVENTS,
        TRANSACTIONS,
        OVERVIEW,
        ADVISOR,
        DATA,
        WALLET,
        TREND_UP,
        TREND_DOWN,
        BALANCE,
        PLUS,
        SEARCH,
        ALERT,
        CHECK,
        ERROR,
        COPY,
        DOWNLOAD,
        REFRESH,
        CALENDAR,
        EDIT,
        TRASH,
        CLOSE
    }

    private Icons() {}

    public static Icon of(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    /** Icon inside a rounded soft-tinted square badge (used in KPI cards and section headers). */
    public static JLabel badge(Kind kind, int boxSize, int iconSize, Color fg, Color bg, int radius) {
        JLabel l = new JLabel(of(kind, iconSize, fg)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setPreferredSize(new Dimension(boxSize, boxSize));
        l.setMinimumSize(new Dimension(boxSize, boxSize));
        l.setMaximumSize(new Dimension(boxSize, boxSize));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setVerticalAlignment(SwingConstants.CENTER);
        return l;
    }

    /** Brand icon badge with purple gradient background. */
    public static JLabel brandBadge(int boxSize) {
        JLabel l = new JLabel(of(Kind.ADVISOR, Math.round(boxSize * 0.56f), Color.WHITE)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x8B5CF6),
                        getWidth(), getHeight(), new Color(0x7C3AED));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setPreferredSize(new Dimension(boxSize, boxSize));
        l.setMinimumSize(new Dimension(boxSize, boxSize));
        l.setMaximumSize(new Dimension(boxSize, boxSize));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setVerticalAlignment(SwingConstants.CENTER);
        return l;
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color color;

        VectorIcon(Kind kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        private static Path2D poly(double[] xs, double[] ys) {
            Path2D p = new Path2D.Double();
            p.moveTo(xs[0], ys[0]);
            for (int i = 1; i < xs.length; i++) p.lineTo(xs[i], ys[i]);
            return p;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            double s = size / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (kind) {
                case DASHBOARD:
                    g2.draw(new RoundRectangle2D.Double(3, 3, 7.5, 7.5, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(13.5, 3, 7.5, 7.5, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(3, 13.5, 7.5, 7.5, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(13.5, 13.5, 7.5, 7.5, 2, 2));
                    break;
                case EVENTS:
                case CALENDAR:
                    g2.draw(new RoundRectangle2D.Double(3, 4.5, 18, 16.5, 3, 3));
                    g2.draw(new Line2D.Double(3, 10, 21, 10));
                    g2.draw(new Line2D.Double(8, 2.5, 8, 6));
                    g2.draw(new Line2D.Double(16, 2.5, 16, 6));
                    break;
                case TRANSACTIONS:
                    g2.draw(new Line2D.Double(4, 8, 19, 8));
                    g2.draw(poly(new double[]{15, 20, 15}, new double[]{4, 8, 12}));
                    g2.draw(new Line2D.Double(20, 16, 5, 16));
                    g2.draw(poly(new double[]{9, 4, 9}, new double[]{12, 16, 20}));
                    break;
                case OVERVIEW:
                    g2.draw(new Line2D.Double(4, 20, 20, 20));
                    g2.draw(new RoundRectangle2D.Double(5, 12, 3.5, 8, 1, 1));
                    g2.draw(new RoundRectangle2D.Double(10.25, 6, 3.5, 14, 1, 1));
                    g2.draw(new RoundRectangle2D.Double(15.5, 9.5, 3.5, 10.5, 1, 1));
                    break;
                case ADVISOR:
                case LOGO:
                    Path2D star = new Path2D.Double();
                    star.moveTo(12, 2.5);
                    star.quadTo(12.5, 11.5, 21.5, 12);
                    star.quadTo(12.5, 12.5, 12, 21.5);
                    star.quadTo(11.5, 12.5, 2.5, 12);
                    star.quadTo(11.5, 11.5, 12, 2.5);
                    star.closePath();
                    g2.draw(star);
                    g2.draw(new Line2D.Double(19, 3, 19, 6));
                    g2.draw(new Line2D.Double(17.5, 4.5, 20.5, 4.5));
                    break;
                case DATA:
                    g2.draw(new Ellipse2D.Double(4, 3.5, 16, 5));
                    g2.draw(new Arc2D.Double(4, 9.5, 16, 5, 180, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Double(4, 15.5, 16, 5, 180, 180, Arc2D.OPEN));
                    g2.draw(new Line2D.Double(4, 6, 4, 18));
                    g2.draw(new Line2D.Double(20, 6, 20, 18));
                    break;
                case SIDEBAR_COLLAPSE:
                    g2.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 3, 3));
                    g2.draw(new Line2D.Double(9.5, 4, 9.5, 20));
                    g2.draw(poly(new double[]{16, 13, 16}, new double[]{9, 12, 15}));
                    break;
                case SIDEBAR_EXPAND:
                    g2.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 3, 3));
                    g2.draw(new Line2D.Double(9.5, 4, 9.5, 20));
                    g2.draw(poly(new double[]{13.5, 16.5, 13.5}, new double[]{9, 12, 15}));
                    break;
                case WALLET:
                    g2.draw(new RoundRectangle2D.Double(3, 5.5, 18, 14, 3, 3));
                    g2.draw(new Line2D.Double(3, 10, 21, 10));
                    g2.fill(new Ellipse2D.Double(14.75, 13.5, 2.5, 2.5));
                    break;
                case TREND_UP:
                    g2.draw(poly(new double[]{3, 9, 13, 21}, new double[]{17, 11, 14, 6}));
                    g2.draw(poly(new double[]{16, 21, 21}, new double[]{6, 6, 11}));
                    break;
                case TREND_DOWN:
                    g2.draw(poly(new double[]{3, 9, 13, 21}, new double[]{7, 13, 10, 18}));
                    g2.draw(poly(new double[]{16, 21, 21}, new double[]{18, 18, 13}));
                    break;
                case BALANCE:
                    g2.draw(new Line2D.Double(12, 4, 12, 20));
                    g2.draw(new Line2D.Double(5, 8, 19, 8));
                    g2.draw(new Line2D.Double(8, 20, 16, 20));
                    g2.draw(new Arc2D.Double(3.5, 11, 5, 4, 180, 180, Arc2D.OPEN));
                    g2.draw(new Arc2D.Double(15.5, 11, 5, 4, 180, 180, Arc2D.OPEN));
                    break;
                case PLUS:
                    g2.draw(new Line2D.Double(12, 5, 12, 19));
                    g2.draw(new Line2D.Double(5, 12, 19, 12));
                    break;
                case SEARCH:
                    g2.draw(new Ellipse2D.Double(4, 4, 12, 12));
                    g2.draw(new Line2D.Double(14.5, 14.5, 20, 20));
                    break;
                case ALERT:
                    Path2D tri = new Path2D.Double();
                    tri.moveTo(12, 3.5);
                    tri.lineTo(21, 19.5);
                    tri.lineTo(3, 19.5);
                    tri.closePath();
                    g2.draw(tri);
                    g2.draw(new Line2D.Double(12, 9.5, 12, 14));
                    g2.fill(new Ellipse2D.Double(11, 16, 2, 2));
                    break;
                case CHECK:
                    g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    g2.draw(poly(new double[]{8, 11, 16}, new double[]{12, 15, 9}));
                    break;
                case ERROR:
                    g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                    g2.draw(new Line2D.Double(9, 9, 15, 15));
                    g2.draw(new Line2D.Double(15, 9, 9, 15));
                    break;
                case COPY:
                    g2.draw(new RoundRectangle2D.Double(8, 8, 12, 12, 2, 2));
                    g2.draw(new RoundRectangle2D.Double(4, 4, 12, 12, 2, 2));
                    break;
                case DOWNLOAD:
                    g2.draw(new Line2D.Double(12, 4, 12, 15));
                    g2.draw(poly(new double[]{8, 12, 16}, new double[]{11, 15, 11}));
                    g2.draw(poly(new double[]{4, 4, 20, 20}, new double[]{16, 20, 20, 16}));
                    break;
                case REFRESH:
                    g2.draw(new Arc2D.Double(4, 4, 16, 16, 40, 280, Arc2D.OPEN));
                    g2.draw(poly(new double[]{16, 20, 20}, new double[]{5, 5, 9}));
                    break;
                case EDIT:
                    g2.draw(new Polygon(new int[]{15, 19, 8, 4, 4}, new int[]{4, 8, 19, 19, 15}, 5));
                    break;
                case TRASH:
                    g2.draw(new Line2D.Double(4, 6.5, 20, 6.5));
                    g2.draw(new Line2D.Double(9, 6.5, 9, 4));
                    g2.draw(new Line2D.Double(9, 4, 15, 4));
                    g2.draw(new Line2D.Double(15, 4, 15, 6.5));
                    g2.draw(new RoundRectangle2D.Double(6, 6.5, 12, 13.5, 2, 2));
                    g2.draw(new Line2D.Double(10, 10, 10, 16.5));
                    g2.draw(new Line2D.Double(14, 10, 14, 16.5));
                    break;
                case CLOSE:
                    g2.draw(new Line2D.Double(6, 6, 18, 18));
                    g2.draw(new Line2D.Double(18, 6, 6, 18));
                    break;
            }
            g2.dispose();
        }
    }
}
