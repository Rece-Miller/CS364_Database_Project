import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

import java.util.List;
import java.util.ArrayList;

public class TableMenu extends JFrame {
    private Database database;

    private List<Field> fields;
    private List<Database.Table> activeTables;
    private Database.Table builtTable;

    private JPanel panel;
    private JButton apply;

    public TableMenu(Database database) {
        super("Tables");
        this.database = database;
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);

        activeTables = new ArrayList<Database.Table>();
        fields = new ArrayList<Field>();

        // create main panel
        panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // add table options
        List<Database.Table> tables = database.getTables();

        // determine width
        int maxWidth = 0;
        for (Database.Table table : tables) {
            JButton button = new JButton(table.getName());
            int width = button.getPreferredSize().width;
            if (width > maxWidth) maxWidth = width;
        }

        // add fields
        for (Database.Table table : tables) {
            Field field = new Field(table, maxWidth);
            panel.add(field);
            fields.add(field);
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        apply = new JButton("Apply");
        footer.add(apply);
        panel.add(footer);

        add(panel);
        pack();
    }

    public void clearTable() {
        activeTables.clear();
        builtTable = null;
        for (Field field : fields) {
            field.useButton.setSelected(false);
        }
    }

    /**
     * Adds a listener to the apply button.
     * @param l the action listener to add
     */
    public void addApplyListener(ActionListener l) {
        apply.addActionListener(l);
    }

    /**
     * @return the current combined table, could be null
     */
    public Database.Table getTable() {
        if (builtTable != null) return builtTable;
        if (activeTables.size() == 0) return null;

        Database.Table table = database.joinTables(activeTables);
        
        builtTable = table;
        return table;
    }

    private class Field extends JPanel {
        public JToggleButton useButton;
        public Database.Table table;

        public Field(Database.Table table, int width) {
            this.table = table;

            useButton = new JToggleButton(table.getName());
            add(useButton);

            useButton.addActionListener(e -> {
                if (this.table == null) return;
                if (activeTables.contains(table)) {
                    activeTables.remove(table);
                } else {
                    activeTables.add(table);
                }
                builtTable = null;
            });


            Dimension size = useButton.getPreferredSize();
            size.width = width;
            useButton.setPreferredSize(size);
            useButton.setMaximumSize(size);
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }
    }
}
