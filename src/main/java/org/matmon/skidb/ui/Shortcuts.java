package org.matmon.skidb.ui;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.List;

/** Keyboard shortcuts for every action button, plus the catalog shown in the Shortcuts tab. */
final class Shortcuts {

    record Entry(String stroke, String display, String description, String group) {
    }

    static final Entry PRINT = new Entry("alt P", "Alt+P", "Print database", "Header");
    static final Entry REFRESH = new Entry("F5", "F5", "Refresh", "Header");

    static final Entry RECORDS_TAB = new Entry("control 1", "Ctrl+1", "Records tab", "Tabs");
    static final Entry QUERY_TAB = new Entry("control 2", "Ctrl+2", "Query tab", "Tabs");
    static final Entry INDEXES_TAB = new Entry("control 3", "Ctrl+3", "Indexes tab", "Tabs");
    static final Entry PARTITIONS_TAB = new Entry("control 4", "Ctrl+4", "Partitions tab", "Tabs");
    static final Entry FOCUS_SHORTCUTS = new Entry("control TAB", "Ctrl+Tab", "Move between sections / focus Shortcuts", "Tabs");

    static final Entry NEW_COLLECTION = new Entry("alt N", "Alt+N", "New collection", "Collections");
    static final Entry DELETE_COLLECTION = new Entry("alt shift D", "Alt+Shift+D", "Delete collection", "Collections");

    static final Entry GENERATE = new Entry("alt shift G", "Alt+Shift+G", "Generate data", "Records");

    static final Entry ADD_RECORD = new Entry("alt A", "Alt+A", "Add record", "Record form");
    static final Entry GET_RECORD = new Entry("alt G", "Alt+G", "Get record", "Record form");
    static final Entry UPDATE_RECORD = new Entry("alt U", "Alt+U", "Update record", "Record form");
    static final Entry DELETE_RECORD = new Entry("alt D", "Alt+D", "Delete record", "Record form");
    static final Entry CLEAR_FORM = new Entry("alt L", "Alt+L", "Clear form", "Record form");
    static final Entry ADD_EXTRA = new Entry("alt E", "Alt+E", "Add extra field", "Record form");

    static final Entry ADD_CONDITION = new Entry("alt C", "Alt+C", "Add condition", "Query");
    static final Entry RUN_QUERY = new Entry("control ENTER", "Ctrl+Enter", "Run query", "Query");

    static final Entry CREATE_INDEX = new Entry("alt I", "Alt+I", "Create index", "Indexes");
    static final Entry CLEAR_LOG = new Entry("alt K", "Alt+K", "Clear log", "Operation log");

    static final Entry ADD_FIELD = new Entry("alt F", "Alt+F", "Add field", "New collection dialog");
    static final Entry CREATE_COLLECTION = new Entry("control ENTER", "Ctrl+Enter", "Create collection", "New collection dialog");
    static final Entry CANCEL = new Entry("ESCAPE", "Esc", "Cancel / close", "Dialogs");
    static final Entry REMOVE_FOCUSED = new Entry("DELETE", "Delete", "Remove focused ✕ button", "Focused controls");

    static final List<Entry> UNIVERSAL = List.of(
            new Entry("SPACE", "Space", "Enter / activate focused button", "Universal shortcuts"),
            new Entry("control TAB", "Ctrl+Tab", "Move between sections (Shift reverses)", "Universal shortcuts"),
            new Entry("TAB", "Tab / Shift+Tab", "Move within current section", "Universal shortcuts"),
            new Entry("PAGE_DOWN", "PgUp / PgDn", "Keyboard scroll focused area", "Universal shortcuts"),
            new Entry("HOME", "Home / End", "Jump to top / bottom of scroll area", "Universal shortcuts"),
            new Entry("", "Mouse wheel", "Scroll without keyboard", "Universal shortcuts"));

    static final List<Entry> ALL = List.of(
            PRINT, REFRESH,
            RECORDS_TAB, QUERY_TAB, INDEXES_TAB, PARTITIONS_TAB, FOCUS_SHORTCUTS,
            NEW_COLLECTION, DELETE_COLLECTION,
            GENERATE,
            ADD_RECORD, GET_RECORD, UPDATE_RECORD, DELETE_RECORD, CLEAR_FORM, ADD_EXTRA,
            ADD_CONDITION, RUN_QUERY,
            CREATE_INDEX,
            CLEAR_LOG,
            ADD_FIELD, CREATE_COLLECTION, CANCEL, REMOVE_FOCUSED);

    private Shortcuts() {
    }

    /** Binds a window-wide shortcut to a button and adds the shortcut to its tooltip. */
    static void bind(AbstractButton button, Entry entry) {
        annotate(button, entry);
        bind(button, entry.stroke(), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Binds a shortcut that only applies while this button itself has keyboard focus. */
    static void bindFocused(AbstractButton button, String stroke, String display, String description) {
        annotate(button, new Entry(stroke, display, description, "Focused button"));
        bind(button, stroke, JComponent.WHEN_FOCUSED);
    }

    /** Adds the shortcut to a component's tooltip when the key binding is registered elsewhere. */
    static void annotate(JComponent component, Entry entry) {
        String tip = component.getToolTipText();
        if (tip == null) {
            component.setToolTipText(entry.description() + " (" + entry.display() + ")");
        } else if (!tip.contains(entry.display())) {
            component.setToolTipText(tip + " (" + entry.display() + ")");
        }
    }

    private static void bind(AbstractButton button, String stroke, int condition) {
        KeyStroke keyStroke = KeyStroke.getKeyStroke(stroke);
        String actionKey = "shortcut." + stroke + "." + System.identityHashCode(button);
        button.getInputMap(condition).put(keyStroke, actionKey);
        button.getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (button.isEnabled()) {
                    button.doClick();
                }
            }
        });
    }
}
