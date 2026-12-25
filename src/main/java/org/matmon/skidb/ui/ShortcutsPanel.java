package org.matmon.skidb.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Dedicated 25%-width tab listing every keyboard shortcut. Focus it with Ctrl+Tab. */
final class ShortcutsPanel extends JPanel {

    private final List<SectionList> sections = new ArrayList<>();
    private JScrollPane scroll;
    private int currentSection;

    ShortcutsPanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.PANEL);
        setBorder(Theme.cardBorder());

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(Theme.sectionHeader("Shortcuts"), BorderLayout.NORTH);
        header.add(Theme.muted("<html>Press <b>Ctrl+Tab</b> to focus this tab and move between sections.</html>"),
                BorderLayout.SOUTH);

        SectionList universal = new SectionList(Shortcuts.UNIVERSAL, false);
        sections.add(universal);
        JPanel pinned = new JPanel(new BorderLayout(0, 4));
        pinned.setOpaque(false);
        pinned.add(title("Universal shortcuts", true), BorderLayout.NORTH);
        pinned.add(universal, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(pinned, BorderLayout.CENTER);

        JPanel content = new ScrollContent();
        Map<String, List<Shortcuts.Entry>> groups = new LinkedHashMap<>();
        for (Shortcuts.Entry entry : Shortcuts.ALL) {
            groups.computeIfAbsent(entry.group(), k -> new ArrayList<>()).add(entry);
        }
        for (Map.Entry<String, List<Shortcuts.Entry>> group : groups.entrySet()) {
            SectionList list = new SectionList(group.getValue(), true);
            sections.add(list);
            JPanel block = new JPanel(new BorderLayout(0, 4));
            block.setOpaque(false);
            block.setAlignmentX(LEFT_ALIGNMENT);
            block.setBorder(new EmptyBorder(6, 0, 6, 0));
            block.add(title(group.getKey(), false), BorderLayout.NORTH);
            block.add(list, BorderLayout.CENTER);
            block.setMaximumSize(new Dimension(Integer.MAX_VALUE, block.getPreferredSize().height));
            content.add(block);
        }

        scroll = Theme.scroll(content);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    void focusPanel() {
        if (sections.isEmpty()) {
            return;
        }
        currentSection = 0;
        focusSectionList(sections.get(0));
    }

    void focusNextSection(int delta) {
        if (sections.isEmpty()) {
            return;
        }
        Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        int index = currentSection;
        for (int i = 0; i < sections.size(); i++) {
            SectionList list = sections.get(i);
            if (owner == list || (owner != null && SwingUtilities.isDescendingFrom(owner, list))) {
                index = i;
                break;
            }
        }
        currentSection = Math.floorMod(index + delta, sections.size());
        focusSectionList(sections.get(currentSection));
    }

    boolean containsFocus(Component component) {
        return component != null && SwingUtilities.isDescendingFrom(component, this);
    }

    private void focusSectionList(SectionList list) {
        if (list.getModel().getSize() > 0 && list.getSelectedIndex() < 0) {
            list.setSelectedIndex(0);
        }
        list.requestFocusInWindow();
        if (list.scrollable && scroll != null) {
            SwingUtilities.invokeLater(() -> list.scrollRectToVisible(
                    new Rectangle(0, 0, Math.max(1, list.getWidth()), Math.max(1, list.getHeight()))));
        }
    }

    private void moveWithinSection(int delta) {
        SectionList list = activeSection();
        if (list == null || list.getModel().getSize() == 0) {
            return;
        }
        int size = list.getModel().getSize();
        int current = list.getSelectedIndex();
        int next = current < 0 ? (delta > 0 ? 0 : size - 1) : Math.floorMod(current + delta, size);
        list.setSelectedIndex(next);
        list.ensureIndexIsVisible(next);
    }

    private SectionList activeSection() {
        Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        for (SectionList list : sections) {
            if (owner == list || (owner != null && SwingUtilities.isDescendingFrom(owner, list))) {
                return list;
            }
        }
        if (sections.isEmpty()) {
            return null;
        }
        return sections.get(Math.min(Math.max(currentSection, 0), sections.size() - 1));
    }

    private static JLabel title(String text, boolean main) {
        JLabel label = Theme.label(text);
        label.setFont(main ? Theme.SECTION : Theme.BOLD);
        label.setForeground(Theme.ACCENT);
        return label;
    }

    private final class SectionList extends JList<Shortcuts.Entry> {
        private final boolean scrollable;

        SectionList(List<Shortcuts.Entry> entries, boolean scrollable) {
            super(model(entries));
            this.scrollable = scrollable;
            setBackground(Theme.PANEL);
            setForeground(Theme.TEXT);
            setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            setFixedCellHeight(24);
            setVisibleRowCount(Math.max(1, entries.size()));
            setCellRenderer(new EntryRenderer());
            setBorder(new EmptyBorder(2, 4, 2, 4));
            Theme.installFocusRing(this);
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    currentSection = sections.indexOf(SectionList.this);
                }
            });
            bindListKey(this, "TAB", "withinNext", () -> moveWithinSection(1));
            bindListKey(this, "shift TAB", "withinPrevious", () -> moveWithinSection(-1));
            bindListKey(this, "PAGE_DOWN", "scrollDown", () -> {
                if (scroll != null) {
                    Theme.scrollByPage(scroll, 1);
                }
            });
            bindListKey(this, "PAGE_UP", "scrollUp", () -> {
                if (scroll != null) {
                    Theme.scrollByPage(scroll, -1);
                }
            });
            bindListKey(this, "HOME", "scrollTop", () -> {
                if (scroll != null) {
                    Theme.scrollToEdge(scroll, true);
                }
            });
            bindListKey(this, "END", "scrollBottom", () -> {
                if (scroll != null) {
                    Theme.scrollToEdge(scroll, false);
                }
            });
        }
    }

    private static DefaultListModel<Shortcuts.Entry> model(List<Shortcuts.Entry> entries) {
        DefaultListModel<Shortcuts.Entry> model = new DefaultListModel<>();
        entries.forEach(model::addElement);
        return model;
    }

    private static void bindListKey(JList<?> list, String stroke, String name, Runnable action) {
        String key = "shortcuts." + name;
        list.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(stroke), key);
        list.getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private static final class EntryRenderer extends JPanel implements ListCellRenderer<Shortcuts.Entry> {
        private final JLabel keys = new JLabel();
        private final JLabel description = new JLabel();

        EntryRenderer() {
            super(new BorderLayout(8, 0));
            setBorder(new EmptyBorder(2, 6, 2, 6));
            keys.setPreferredSize(new Dimension(112, 20));
            keys.setFont(Theme.BOLD);
            description.setFont(Theme.BASE);
            add(keys, BorderLayout.WEST);
            add(description, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Shortcuts.Entry> list,
                                                      Shortcuts.Entry entry, int index, boolean selected, boolean focus) {
            setBackground(selected ? Theme.SELECTION : Theme.PANEL);
            keys.setForeground(selected ? Theme.TEXT : Theme.ACCENT);
            keys.setText(entry.display());
            description.setForeground(Theme.TEXT);
            description.setText(entry.description());
            return this;
        }
    }

    private static final class ScrollContent extends JPanel implements Scrollable {
        ScrollContent() {
            super();
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Theme.PANEL);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(16, visibleRect.height - 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
