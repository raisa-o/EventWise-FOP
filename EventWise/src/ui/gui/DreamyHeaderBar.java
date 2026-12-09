package ui.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.ImageObserver;
import java.net.URL;

/**
 * Header bar that plays ONE looping sakura GIF (cherry blossoms under a pastel
 * sky) as its background, "cover"-fitted: the GIF is uniformly scaled up
 * (zoomed, never stretched) until it fills the whole bar, with the horizontal
 * overflow center-cropped. The GIF animates frame by frame behind the title
 * and pills, which stay fully readable on top.
 */
public class DreamyHeaderBar extends JPanel {
    private static final String GIF_PATH = "/ui/images/sakura_header.gif";

    private final Image gif;        // the ORIGINAL animated image
    private final int srcW, srcH;   // natural GIF dimensions

    /** Observer: repaints this bar whenever the GIF advances a frame. */
    private final ImageObserver frameObserver = new ImageObserver() {
        @Override public boolean imageUpdate(Image img, int flags, int x, int y, int w, int h) {
            if ((flags & (FRAMEBITS | ALLBITS)) != 0) {
                repaint();
                return true;    // keep observing: loop through every frame
            }
            return (flags & (ERROR | ABORT)) == 0;
        }
    };

    public DreamyHeaderBar(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(Theme.HEADER_BG);

        Image loaded = null;
        int w = 1, h = 1;
        URL url = DreamyHeaderBar.class.getResource(GIF_PATH);
        if (url != null) {
            ImageIcon icon = new ImageIcon(url);   // blocks until first frame decodes
            loaded = icon.getImage();
            w = Math.max(1, icon.getIconWidth());
            h = Math.max(1, icon.getIconHeight());
        }
        gif = loaded;
        srcW = w;
        srcH = h;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth(), h = getHeight();

        // base color behind everything (also the fallback if the GIF is missing)
        g2.setColor(getBackground());
        g2.fillRect(0, 0, w, h);

        if (gif != null && w > 0 && h > 0) {
            // "cover" fit: uniform zoom to fill the header (scale to the larger ratio),
            // then center-crop the horizontal overflow. Never stretches the GIF.
            float scale = Math.max(w / (float) srcW, h / (float) srcH);
            int drawW = Math.round(srcW * scale);
            int drawH = Math.round(srcH * scale);
            int x = (w - drawW) / 2;   // center: crop equally left/right
            g2.drawImage(gif, x, 0, drawW, drawH, frameObserver);

            // gentle tint overlay so the header title and pills stay readable
            g2.setColor(new Color(0xDD, 0xA9, 0xF5, 130));   // HEADER_BG, ~51% opacity
            g2.fillRect(0, 0, w, h);
        }
        g2.dispose();
    }
}
