package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Line icons drawn with Java2D (no image files needed). */
public final class Icons {

    public static final int HOME = 0;
    public static final int CALENDAR = 1;
    public static final int RECEIPT = 2;
    public static final int CHART = 3;
    public static final int BULB = 4;
    public static final int WALLET = 5;
    public static final int ARROW_UP = 6;
    public static final int ARROW_DOWN = 7;
    public static final int BALANCE = 8;

    private Icons() {
    }

    public static Icon of(final int kind, final int size, final Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                draw(g2, kind, size, color);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    // Icon on a rounded coloured square
    public static Icon badge(final int kind, final int box, final int iconSize, final Color fg, final Color bg) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(x, y, box, box, 12, 12);
                g2.translate(x + (box - iconSize) / 2, y + (box - iconSize) / 2);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                draw(g2, kind, iconSize, fg);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return box;
            }

            @Override
            public int getIconHeight() {
                return box;
            }
        };
    }

    // drawn on a 24 x 24 grid and scaled to the requested size
    private static void draw(Graphics2D g2, int kind, int size, Color color) {
        double s = size / 24.0;
        g2.scale(s, s);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (kind) {
            case HOME: {
                Path2D p = new Path2D.Double();
                p.moveTo(3.5, 11);
                p.lineTo(12, 3.8);
                p.lineTo(20.5, 11);
                g2.draw(p);
                Path2D body = new Path2D.Double();
                body.moveTo(5.5, 9.6);
                body.lineTo(5.5, 20);
                body.lineTo(18.5, 20);
                body.lineTo(18.5, 9.6);
                g2.draw(body);
                g2.draw(new Line2D.Double(10, 20, 10, 14));
                g2.draw(new Line2D.Double(14, 20, 14, 14));
                g2.draw(new Line2D.Double(10, 14, 14, 14));
                break;
            }
            case CALENDAR: {
                g2.draw(new RoundRectangle2D.Double(3.5, 5.5, 17, 15, 4, 4));
                g2.draw(new Line2D.Double(3.5, 10.5, 20.5, 10.5));
                g2.draw(new Line2D.Double(8, 3.2, 8, 7.2));
                g2.draw(new Line2D.Double(16, 3.2, 16, 7.2));
                g2.fill(new Ellipse2D.Double(7.2, 13.2, 2.2, 2.2));
                g2.fill(new Ellipse2D.Double(11, 13.2, 2.2, 2.2));
                break;
            }
            case RECEIPT: {
                Path2D p = new Path2D.Double();
                p.moveTo(5.5, 3.5);
                p.lineTo(18.5, 3.5);
                p.lineTo(18.5, 20.5);
                p.lineTo(16, 18.8);
                p.lineTo(14, 20.5);
                p.lineTo(12, 18.8);
                p.lineTo(10, 20.5);
                p.lineTo(8, 18.8);
                p.lineTo(5.5, 20.5);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Double(9, 8.5, 15, 8.5));
                g2.draw(new Line2D.Double(9, 12.5, 15, 12.5));
                break;
            }
            case CHART: {
                g2.draw(new Line2D.Double(4, 20, 20, 20));
                g2.draw(new RoundRectangle2D.Double(5.5, 12, 3.4, 8, 1.5, 1.5));
                g2.draw(new RoundRectangle2D.Double(10.3, 6.5, 3.4, 13.5, 1.5, 1.5));
                g2.draw(new RoundRectangle2D.Double(15.1, 9.5, 3.4, 10.5, 1.5, 1.5));
                break;
            }
            case BULB: {
                g2.draw(new Arc2D.Double(6, 3.2, 12, 12.4, -50, 280, Arc2D.OPEN));
                g2.draw(new Line2D.Double(9.2, 15.4, 9.2, 17.6));
                g2.draw(new Line2D.Double(14.8, 15.4, 14.8, 17.6));
                g2.draw(new Line2D.Double(9.4, 17.6, 14.6, 17.6));
                g2.draw(new Line2D.Double(10.2, 20.4, 13.8, 20.4));
                break;
            }
            case WALLET: {
                g2.draw(new RoundRectangle2D.Double(3.5, 6.5, 17, 13, 4, 4));
                Path2D flap = new Path2D.Double();
                flap.moveTo(4.5, 6.8);
                flap.lineTo(15.5, 4);
                flap.lineTo(16.5, 6.5);
                g2.draw(flap);
                g2.fill(new Ellipse2D.Double(14.6, 11.6, 2.8, 2.8));
                break;
            }
            case ARROW_UP: {
                g2.draw(new Line2D.Double(12, 19, 12, 5.5));
                g2.draw(new Line2D.Double(6.2, 11, 12, 5.2));
                g2.draw(new Line2D.Double(17.8, 11, 12, 5.2));
                break;
            }
            case ARROW_DOWN: {
                g2.draw(new Line2D.Double(12, 5, 12, 18.5));
                g2.draw(new Line2D.Double(6.2, 13, 12, 18.8));
                g2.draw(new Line2D.Double(17.8, 13, 12, 18.8));
                break;
            }
            default: { // BALANCE
                g2.draw(new Line2D.Double(12, 4, 12, 19.5));
                g2.draw(new Line2D.Double(8, 19.5, 16, 19.5));
                g2.draw(new Line2D.Double(5, 7.5, 19, 7.5));
                g2.draw(new Line2D.Double(5, 7.5, 2.8, 13.5));
                g2.draw(new Line2D.Double(5, 7.5, 7.2, 13.5));
                g2.draw(new Arc2D.Double(2.8, 11.5, 4.4, 4, 180, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Double(19, 7.5, 16.8, 13.5));
                g2.draw(new Line2D.Double(19, 7.5, 21.2, 13.5));
                g2.draw(new Arc2D.Double(16.8, 11.5, 4.4, 4, 180, 180, Arc2D.OPEN));
                break;
            }
        }
    }
}
