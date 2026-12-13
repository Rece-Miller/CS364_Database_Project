import javax.swing.*;
import java.awt.*;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class UpdateMenu extends ModifyMenu {
    List<SetField> setFields;
    JButton addButton;
    JPanel footer;

    public UpdateMenu(Database database) {
        init(database, "Update");
        setFields = new ArrayList<>();
        addButton = new JButton("Add Attribute");
        addButton.addActionListener(e -> addSetField());
        footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.add(addButton);
        footer.add(submitButton);
    }

    @Override 
    protected void changeTable() {
        // remove all old column fields
        columnFields.clear();
        setFields.clear();
        removeAll();
        add(centeredPanel(tableComboBox));

        Database.Table table = getTable();

        // skip prompt selection
        if (table == null) {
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
        addSetField();
        add(footer);
        revalidate();
        repaint();
    }

    @Override
    protected void submit() {
        boolean invalid1 = sanitizeFields();
        boolean invalid2 = sanitizeSetFields();
        if (invalid1 || invalid2) {
            Util.showInvalidInput(this);
            return;
        };

        // get selected table
        Database.Table table = getTable();

        // key map
        HashMap<String, String> keys = new HashMap<String, String>();

        // populate keys map
        for (ColumnField columnField : columnFields) {
            keys.put(columnField.column.getName(), 
                columnField.inputField.getText().trim());
        }

        // variable map
        HashMap<String, String> vars = new HashMap<String, String>();

        // populate variable map
        for (SetField setField : setFields) {
            vars.put((String) setField.columnSelect.getSelectedItem(),
                setField.valueField.getText().trim());
        }

        // update the tuple
        database.updateTuple(table, keys, vars);
    }

    @Override
    protected void addColumns() {
        // get selected table
        Database.Table table = getTable();

        for (Database.Column column : table.getPrimaryColumns()) {
            ColumnField columnField = new ColumnField(table, column);
            columnFields.add(columnField);
        }
    }

    /**
     * Adds a setField to the UI.
     */
    private void addSetField() {
        Database.Table table = getTable();
        
        SetField setField = new SetField(table);

        remove(footer);

        setFields.add(setField);
        add(setField);
        
        add(footer);
        revalidate();
        repaint();
    }

    /**
     * Removes a set field.
     * @param setField the field to remove
     */
    private void removeSetField(SetField setField) {
        if (setFields.size() == 1) return;
        setFields.remove(setField);
        remove(setField);
        revalidate();
        repaint();
    }

    /**
     * Sanitizes all set fields.
     * @return true if any where invalid
     */
    protected boolean sanitizeSetFields() {
        Database.Table table = getTable();

        boolean invalid = false;
        for (SetField setField : setFields) { 
            String input = setField.valueField.getText().trim();
            Database.Column column = table.getColumn(
                (String) setField.columnSelect.getSelectedItem());

            String sanitized = 
                Util.sanitizeInput(input, column.getType());
            if (!input.equals(sanitized)) invalid = true;
            setField.valueField.setText(sanitized);
        }
        return invalid;
    }

    /**
     * Class that represents a graphical attribute setter.
     * Represented as [Attribute] = [Value].
     */
    public class SetField extends JPanel {
        // UI elements
        public JComboBox<String> columnSelect;
        public JLabel equals;
        public JTextField valueField;
        public JButton remove;

        /**
         * Constructs a Field.
         * @param table the table the field applies to
         */
        public SetField(Database.Table table) {
            super(new FlowLayout(FlowLayout.CENTER));

            // fill table options
            columnSelect = new JComboBox<String>(
                table.getColumnNames().toArray(new String[0]));

            equals = new JLabel("=");
            valueField = new JTextField(15);

            // button to remove the filter
            remove = new JButton("X");
            remove.addActionListener(e -> removeSetField(this));

            // add to the field
            add(columnSelect);
            add(equals);
            add(valueField);
            add(remove);
        }
    }
}
