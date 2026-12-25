package org.matmon.skidb.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Dedicated 25%-width tab listing every keyboard shortcut. Focus it with Ctrl+Tab. */
final class ShortcutsPanel extends JPanel {

    private final JTextPane pane = new JTextPane();

    ShortcutsPanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.PANEL);
        setBorder(Theme.cardBorder());

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(Theme.sectionHeader("Shortcuts"), BorderLayout.NORTH);
        header.add(Theme.muted("<html>Press <b>Ctrl+Tab</b> to focus this tab.</html>"), BorderLayout.SOUTH);

        pane.setContentType("text/html");
        pane.setText(html());
        pane.setEditable(false);
        pane.setFocusable(true);
        pane.setBackground(Theme.PANEL);
        pane.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = Theme.scroll(pane);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    void focusPanel() {
        pane.requestFocusInWindow();
        pane.setCaretPosition(0);
    }

    boolean containsFocus(Component component) {
        return component != null && SwingUtilities.isDescendingFrom(component, this);
    }

    private static String html() {
        String accent = color(Theme.ACCENT);
        String text = color(Theme.TEXT);
        String muted = color(Theme.MUTED);
        Map<String, List<Shortcuts.Entry>> groups = new LinkedHashMap<>();
        for (Shortcuts.Entry entry : Shortcuts.ALL) {
            groups.computeIfAbsent(entry.group(), k -> new java.util.ArrayList<>()).add(entry);
        }

        StringBuilder out = new StringBuilder("<html><body style='font-family:SansSerif;font-size:11px'>");
        out.append("<table width='100%' cellspacing='0' cellpadding='4'>");
        for (Map.Entry<String, List<Shortcuts.Entry>> group : groups.entrySet()) {
            out.append("<tr><td colspan='2'><b><font color='").append(accent).append("'>")
                    .append(escape(group.getKey())).append("</font></b></td></tr>");
            for (Shortcuts.Entry entry : group.getValue()) {
                out.append("<tr><td width='34%'><b><font color='").append(accent).append("'>")
                        .append(escape(entry.display())).append("</font></b></td><td><font color='")
                        .append(text).append("'>").append(escape(entry.description())).append("</font></td></tr>");
            }
        }
        out.append("<tr><td><b><font color='").append(accent).append("'>Delete</font></b></td>")
                .append("<td><font color='").append(text).append("'>Remove focused ✕ button</font></td></tr>");
        out.append("</table>");
        out.append("<p><font color='").append(muted).append("'>Tab / Shift+Tab moves focus; ")
                .append("focused controls get a thick orange border.<br>")
                .append("Dialogs: Enter confirms, Esc cancels.</font></p>");
        out.append("</body></html>");
        return out.toString();
    }

    private static String color(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
