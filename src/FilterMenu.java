import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class FilterMenu extends JFrame {
        private Database database;
        // current active table
        private Database.Table table;

        // UI elements
        private List<Field> fields;
        private JPanel mainPanel;
        private JPanel fieldPanel;
        private JPanel buttonPanel;
        private JButton apply;
        private boolean valid;

        public FilterMenu(Database database) {
            // settings
            super("Filters");
            this.database = database;
            this.table = null;
            this.valid = false;
            setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            setLayout(new BorderLayout());
            fields = new ArrayList<Field>();

            // create main panel
            mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // create footer
            fieldPanel = new JPanel();
            fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
            buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

            // button to add filters
            JButton addFilter = new JButton("Add Filter");
            addFilter.setAlignmentX(Component.CENTER_ALIGNMENT);
            addFilter.addActionListener(e -> {
                if (table == null) return;
                Field field = new Field(table);
                fields.add(field);

                // fix order and add
                fieldPanel.add(field);
                fieldPanel.revalidate();
                fieldPanel.repaint();
                
                // resize window as needed
                pack();
            });
            buttonPanel.add(addFilter);

            // button to apply the filters
            apply = new JButton("Apply") {
                @Override
                protected void fireActionPerformed(ActionEvent e) {
                    valid = true;
                    for (Field field : fields) {
                        Database.Column column = table.getColumn(
                            (String) field.columnSelect.getSelectedItem());

                        String input = field.valueField.getText().trim();
                        String sanitized =
                            Util.sanitizeInput(input, column.getType());
                        if (!input.equals(sanitized)) valid = false;
                        field.valueField.setText(sanitized);
                    }
                    if (!valid) Util.showInvalidInput(this);

                    super.fireActionPerformed(e);
                }
            };
            buttonPanel.add(apply);

            mainPanel.add(fieldPanel, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            add(mainPanel);
            pack();
        }

        /**
         * Sets the current active table.
         * Does nothing if the table is the same, clears fields if different.
         * @return whether the table changed
         */
        public boolean setTable(Database.Table table) {
            if (this.table != null && table != null &&
                this.table.getName().equals(table.getName())
            ) return false;
            this.table = table;
            fields.clear();
            fieldPanel.removeAll();
            fieldPanel.revalidate();
            fieldPanel.repaint();
            pack();
            return true;
        }

        /**
         * Add a listener for when the apply button is pressed.
         */
        public void addApplyListener(ActionListener a) {
            apply.addActionListener(a);
        }

        /**
         * @return whether the inputs were valid
         */
        public boolean isValidInputs() {
            return valid;
        }

        /**
         * Set the fields based on a list of filters.
         */
        public void setFilters(List<Database.Filter> filters) {
            if (table == null) return;
            fields.clear();
            for (int i = 0; i < filters.size(); i++) {
                Field field = new Field(table, filters.get(i));
                fields.add(field);
                fieldPanel.add(field);
            }
            fieldPanel.revalidate();
            fieldPanel.repaint();
            pack();
        }

        /**
         * Get the filters from the input fields.
         * @return a list of filters
         */
        public List<Database.Filter> getFilters() {
            ArrayList<Database.Filter> filters =
                new ArrayList<Database.Filter>();
            for (Field field : fields) {
                filters.add(field.getFilter());
            }
            return filters;
        }

        /**
         * Removes a filter.
         * @param field the field of the filter to remove
         */
        private void removeField(Field field) {
            fields.remove(field);
            fieldPanel.remove(field);
            fieldPanel.revalidate();
            fieldPanel.repaint();
            pack();
        }

        /**
         * Class that represents a graphical filter component.
         * Represented as [Attribute] [Operator (>, <, =, etc.)] [Value].
         */
        public class Field extends JPanel {
            // UI elements
            public JComboBox<String> columnSelect;
            public JComboBox<String> symbolSelect;
            public JTextField valueField;
            public JButton remove;
            
            /**
             * Constructs a Field.
             * @param table the table the filter applies to
             */
            public Field(Database.Table table) {
                super(new FlowLayout(FlowLayout.CENTER));

                // fill table options
                columnSelect = new JComboBox<String>(
                    table.getColumnNames().toArray(new String[0]));

                // possible operators
                symbolSelect = new JComboBox<String>(new String[]{
                    "=", "!=", "<", "<=", ">", ">=", "LIKE"
                });
                valueField = new JTextField(15);

                // button to remove the filter
                remove = new JButton("X");
                remove.addActionListener(e -> removeField(this));

                // add to the field
                add(columnSelect);
                add(symbolSelect);
                add(valueField);
                add(remove);
            }
            
            /**
             * Constructs a Field with starting values.
             * @param table the table it applies to
             * @param columnName the name of the attribute it applies to
             * @param symbol the mathematical operator
             * @param value  the right hand side of the operation
             */
            public Field(
                Database.Table table, String columnName,
                String symbol, String value
            ) {
                this(table);
                columnSelect.setSelectedItem(columnName);
                symbolSelect.setSelectedItem(symbol);
                valueField.setText(value);
            }
            
            /**
             * Constructs a Field from a filter.
             * @param table  the table the filter applies to
             * @param filter the filter to create from
             */
            public Field(Database.Table table, Database.Filter filter) {
                this(
                    table,
                    filter.getColumnName(),
                    filter.getSymbol(),
                    filter.getValue());
            }

            /**
             * Creates a filter from the field.
             * @return the filter
             */
            public Database.Filter getFilter() {
                return database.new Filter(
                    (String) columnSelect.getSelectedItem(),
                    (String) symbolSelect.getSelectedItem(),
                    valueField.getText()  
                );
            }
        }
    }

