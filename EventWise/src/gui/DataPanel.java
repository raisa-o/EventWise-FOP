package gui;

import exception.DataFileException;
import model.BudgetEntry;
import model.Event;
import service.EventManager;
import storage.FileHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Data Management view: inspect real .txt storage files, verify integrity through FileHandler,
 * and export formatted summary snapshots.
 */
public class DataPanel extends JPanel {
    private final EventManager manager;
    private final String dataPath;

    private final JLabel countsDesc = Theme.label("", Theme.SMALL, Theme.MUTED);
    private final JLabel pathValue = Theme.label("", Theme.MONO, Theme.TEXT);
    private final JComboBox<String> filePicker = new JComboBox<>(new String[]{"events.txt", "entries.txt", "categories.txt"});
    private final JTextArea filePreview = new JTextArea(6, 40);

    private final JPanel statusBanner = new JPanel(new BorderLayout(12, 0));
    private final JLabel statusTitle = Theme.label("Storage Synchronized", Theme.SUBHEADING, Theme.GREEN);
    private final JLabel statusDetail = Theme.label("", Theme.SMALL, Theme.TEXT_SECONDARY);
    private final JLabel statusCodePill = Theme.pill("VERIFIED", Theme.GREEN, Theme.GREEN_SOFT);
    private boolean lastVerifyOk = true;

    public DataPanel(EventManager manager, String dataPath) {
        this.manager = manager;
        this.dataPath = dataPath;

        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // ---- Header ----
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("Data Management", Theme.HERO, Theme.TEXT));
        titles.add(Box.createVerticalStrut(3));
        titles.add(Theme.label("Inspect local .txt storage files, verify FileHandler integrity, and export records.",
                Theme.BODY, Theme.MUTED));
        add(titles, BorderLayout.NORTH);

        // ---- Top 2 Cards + Bottom Status ----
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel twoCols = new JPanel(new GridLayout(1, 2, 16, 0));
        twoCols.setOpaque(false);
        twoCols.add(buildExportCard());
        twoCols.add(buildVerifyCard());

        body.add(twoCols, BorderLayout.NORTH);
        body.add(buildStatusCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildExportCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        head.setOpaque(false);
        head.add(Icons.badge(Icons.Kind.DATA, 40, 20, Theme.BLUE, Theme.BLUE_SOFT, 10));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(Theme.label("EventWise Storage & Export", Theme.HEADING, Theme.TEXT));
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(countsDesc);
        head.add(titleBox);
        card.add(head, BorderLayout.NORTH);

        JPanel infoBox = Theme.card(Theme.BG, Theme.BORDER, 10, new Insets(10, 12, 10, 12));
        infoBox.setLayout(new BorderLayout(8, 0));
        infoBox.add(Theme.label("Data Folder", Theme.SMALL_BOLD, Theme.MUTED), BorderLayout.WEST);
        infoBox.add(pathValue, BorderLayout.EAST);
        card.add(infoBox, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        FlatButton exportBtn = FlatButton.accent("Export Report (.txt)");
        exportBtn.setIcon(Icons.of(Icons.Kind.DOWNLOAD, 14, Color.WHITE));
        exportBtn.addActionListener(e -> exportReport());

        FlatButton copyPathBtn = FlatButton.outline("Copy Folder Path");
        copyPathBtn.setIcon(Icons.of(Icons.Kind.COPY, 14, Theme.TEXT));
        copyPathBtn.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(dataPath), null);
            setStatus(true, "Copied Data Path", "Data directory path copied to clipboard: " + dataPath, "COPIED");
        });

        btns.add(exportBtn);
        btns.add(copyPathBtn);
        card.add(btns, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildVerifyCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(false);
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconWrap.setOpaque(false);
        iconWrap.add(Icons.badge(Icons.Kind.CHECK, 38, 18, Theme.GREEN, Theme.GREEN_SOFT, 10));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(Theme.label("Inspect & Verify .txt Files", Theme.HEADING, Theme.TEXT));
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(Theme.label("Live preview of local storage files.", Theme.CAPTION, Theme.MUTED));

        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.add(iconWrap, BorderLayout.WEST);
        left.add(titleBox, BorderLayout.CENTER);
        head.add(left, BorderLayout.CENTER);

        Theme.styleCombo(filePicker);
        filePicker.setPreferredSize(new Dimension(135, 34));
        filePicker.addActionListener(e -> loadSelectedFilePreview());
        head.add(filePicker, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        filePreview.setEditable(false);
        filePreview.setFont(Theme.MONO);
        filePreview.setForeground(Theme.TEXT);
        filePreview.setBackground(Theme.BG);
        filePreview.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane sp = Theme.scrollPane(filePreview);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        sp.setPreferredSize(new Dimension(200, 120));
        card.add(sp, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        FlatButton verifyBtn = FlatButton.primary("Verify Storage Integrity");
        verifyBtn.setIcon(Icons.of(Icons.Kind.REFRESH, 14, Color.WHITE));
        verifyBtn.addActionListener(e -> verifyFiles());
        btns.add(verifyBtn);
        card.add(btns, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildStatusCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        card.add(Theme.label("Storage Status & Feedback", Theme.HEADING, Theme.TEXT), BorderLayout.NORTH);

        statusBanner.setOpaque(true);
        statusBanner.setBorder(new EmptyBorder(14, 16, 14, 16));
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(statusTitle);
        txt.add(Box.createVerticalStrut(3));
        txt.add(statusDetail);

        statusBanner.add(txt, BorderLayout.CENTER);
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(statusCodePill);
        statusBanner.add(right, BorderLayout.EAST);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(statusBanner, BorderLayout.NORTH);
        card.add(holder, BorderLayout.CENTER);
        return card;
    }

    private void setStatus(boolean ok, String title, String detail, String pillText) {
        this.lastVerifyOk = ok;
        statusBanner.setBackground(ok ? new Color(0xF0FDF4) : new Color(0xFEF2F2));
        statusBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ok ? Theme.GREEN_BORDER : Theme.RED_BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        statusTitle.setText(title);
        statusTitle.setForeground(ok ? Theme.GREEN : Theme.RED);
        statusDetail.setText(detail);
        statusCodePill.setText(pillText);
        statusCodePill.setForeground(ok ? Theme.GREEN : Theme.RED);
        statusCodePill.setBackground(ok ? Theme.GREEN_SOFT : Theme.RED_SOFT);
        statusBanner.revalidate();
        statusBanner.repaint();
    }

    public void refresh() {
        int evCount = manager.getEventCount();
        int enCount = manager.getEntryCount();
        countsDesc.setText("Auto-saves " + evCount + " tracked event" + (evCount == 1 ? "" : "s")
                + " and " + enCount + " transaction record" + (enCount == 1 ? "" : "s") + ".");
        String shortPath = dataPath.length() > 42 ? "..." + dataPath.substring(dataPath.length() - 39) : dataPath;
        pathValue.setText(shortPath);
        pathValue.setToolTipText(dataPath);
        loadSelectedFilePreview();
        if (lastVerifyOk) {
            setStatus(true,
                    "Success: All EventWise records synchronized",
                    evCount + " event(s) and " + enCount + " transaction(s) are persisted in events.txt, entries.txt, and categories.txt.",
                    "SYNC OK");
        }
    }

    private void loadSelectedFilePreview() {
        String fname = (String) filePicker.getSelectedItem();
        if (fname == null) return;
        File f = new File(dataPath, fname);
        if (!f.exists()) {
            filePreview.setText("(File not found: " + f.getAbsolutePath() + ")");
            return;
        }
        try {
            String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
            filePreview.setText(content.isEmpty() ? "(File is currently empty)" : content);
            filePreview.setCaretPosition(0);
        } catch (IOException ex) {
            filePreview.setText("Error reading file: " + ex.getMessage());
        }
    }

    private void verifyFiles() {
        try {
            FileHandler fh = new FileHandler(dataPath);
            int cats = fh.loadCategories().length;
            int evs = fh.loadEvents().length;
            int ens = fh.loadEntries().length;
            loadSelectedFilePreview();
            setStatus(true,
                    "Verification Passed: All storage files are valid",
                    "Parsed " + cats + " categories, " + evs + " events, and " + ens + " entries from disk without errors.",
                    "HTTP 200 / OK");
        } catch (DataFileException ex) {
            setStatus(false,
                    "Verification Error: " + ex.getClass().getSimpleName(),
                    ex.getMessage(),
                    "ERR_DATA_FILE");
        }
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export EventWise Financial Report");
        chooser.setSelectedFile(new File("eventwise_export.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File target = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(target, StandardCharsets.UTF_8)) {
            pw.println("EventWise Financial Export");
            pw.println("Data Source: " + dataPath);
            pw.println("====================================================");
            for (Event ev : manager.getEvents()) {
                int id = ev.getEventId();
                pw.printf("%s | %s | Date: %s | Allocated: %s%n",
                        Theme.eventCode(id), ev.getName(), ev.getEventDate(), Theme.money(ev.getAllocatedBudget()));
                pw.printf("  Income: %s | Expenses: %s%n",
                        Theme.money(manager.getTotalIncome(id)),
                        Theme.money(manager.getTotalExpenses(id)));
                for (BudgetEntry be : manager.getEntries(id, null)) {
                    pw.printf("    - [%s] %s | %s | %s | %s%n",
                            be.getDateRecorded(), be.getEntryType(), be.getCategory(),
                            be.getDescription(), Theme.money(be.getAmount()));
                }
                pw.println();
            }
            setStatus(true,
                    "Export Complete: Saved TXT report",
                    "Exported " + manager.getEventCount() + " event(s) and " + manager.getEntryCount()
                            + " transaction(s) to " + target.getAbsolutePath(),
                    "EXPORTED");
        } catch (IOException ex) {
            setStatus(false, "Export Failed", ex.getMessage(), "ERR_EXPORT");
        }
    }
}
