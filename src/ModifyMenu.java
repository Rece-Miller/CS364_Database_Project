import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * A menu used for creating tuples in the database.
 */
public abstract class ModifyMenu extends MenuPanel {
    protected Database database;

    // all columns for the current table
    protected List<ColumnField> columnFields;

    // GUI components
    protected JComboBox<String> tableComboBox;
    protected JButton submitButton;

    /**
     * Initializes the menu.
     * @param database   the database the menu will modify
     * @param submitName the text on the button
     */
    protected void init(Database database, String submitName) {
        this.database = database;
        columnFields = new ArrayList<ColumnField>();

        // set style
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // all tables
        List<Database.Table> tables = database.getTables();
        // all table names
        String[] tableOptions = new String[tables.size() + 1];
        tableOptions[0] = "Select Table";

        // populate the nameToTableMap and tableNames
        for (int i = 0; i < tables.size(); i++) {
            Database.Table table = tables.get(i);
            String name = table.getName();
            tableOptions[i + 1] = name;
        }

        // table selector
        tableComboBox = new JComboBox<>(tableOptions);
        add(centeredPanel(tableComboBox));

        // button to submit modification
        submitButton = new JButton(submitName);
        add(centeredPanel(submitButton));

        // on selected table changed
        tableComboBox.addActionListener(e -> changeTable());

        // on create button pressed
        submitButton.addActionListener(e -> submit());
    }

    /**
     * @return the currently selected table, null if none selected
     */
    protected Database.Table getTable() {
        String tableName = (String) tableComboBox.getSelectedItem();
        if (tableName.equals("Select Table")) return null;
        return database.getTable(tableName);
    }

    /**
     * @return a JPanel that centers its children
     */
    protected JPanel centeredPanel(Component component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.add(component);
        return panel;
    }
 
    /**
     * Changes the menu for the newly selected table.
     */
    protected void changeTable() {
        // remove all old column fields
        columnFields.clear();
        removeAll();
        add(centeredPanel(tableComboBox));

        String tableName = (String) tableComboBox.getSelectedItem();

        // skip prompt selection
        if (tableName.equals("Select Table")) {
            revalidate();
            repaint();
            return;
        }

        // get column fields
        addColumns();

        // for each column
        for (ColumnField columnField : columnFields) {
            // create the field's row
            JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
            columnField.label.setHorizontalAlignment(SwingConstants.RIGHT);
            
            // add
            row.add(columnField.label);
            row.add(columnField.inputField);
            add(row);
        }

        // update the panel
        add(centeredPanel(submitButton));
        revalidate();
        repaint();
    }

    /**
     * Takes the entered values and attempts to create the tuple.
     */
    protected abstract void submit();

    /**
     * Adds column fields to the list
     */
    protected abstract void addColumns();

    /**
     * Sanitizes all column fields.
     * @return true if any where invalid
     */
    protected boolean sanitizeFields() {
        boolean invalid = false;
        for (ColumnField columnField : columnFields) { 
            String input = columnField.inputField.getText().trim();
            String sanitized = 
                Util.sanitizeInput(input, columnField.column.getType());
            if (!input.equals(sanitized)) invalid = true;
            columnField.inputField.setText(sanitized);
        }
        return invalid;
    }

    /**
     * The GUI components for a database column.
     */
    final class ColumnField {
        public Database.Column column;
        public JLabel label;
        public JTextField inputField;

        /**
         * Constructs a ColumnField.
         * @param column the database column to create GUI components for
         * @param table the table the column belongs to
         */
        public ColumnField(Database.Table table, Database.Column column) {
            this.column = column;

            // create GUI components
            label = new JLabel(
                column.getName() + 
                (table.getPrimaryColumns().contains(column) ?
                    " (Primary Key)" : "") +
                (table.getForeignColumns().contains(column) ?
                    " (Foreign Key)" : "") +
                " (" + Util.getFriendlyType(column.getType()) + ")");
 
            inputField = new JTextField(15);
        }
    }
}
