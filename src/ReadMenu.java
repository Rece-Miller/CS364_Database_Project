import javax.swing.*;
import javax.swing.table.*;

import java.awt.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.ArrayList;
import java.util.List;

/**
 * A menu used for creating tuples in the database.
 */
public class ReadMenu extends Menu {
    private Database database;

    // UI elements
    private JPanel header;
    private JPanel footer;
    private JComboBox<String> tableSelect;

    // filter information
    private FilterMenu filterMenu;
    private List<Database.Filter> filters;

    /**
     * Constructs the read menu.
     */
    public ReadMenu(Database database) {
        this.database = database;
        // set style
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header = new JPanel(new FlowLayout(FlowLayout.CENTER));

        // all tables
        List<Database.Table> tables = database.getTables();

        // table options
        // TODO: allow multiple tables to be selected and join on keys?
        String[] tableOptions = new String[tables.size() + 1];
        tableOptions[0] = "Select Table";

        // populate the table options
        for (int i = 0; i < tables.size(); i++) {
            tableOptions[i + 1] = tables.get(i).getName();
        }

        // table selector
        tableSelect = new JComboBox<String>(tableOptions);
        tableSelect.addActionListener(e -> {
            filters.clear();
            changeTable();
        });

        // filter menu
        JButton filterButton = new JButton("Filters");
        filterMenu = null;
        filters = new ArrayList<Database.Filter>();
        filterButton.addActionListener(e -> openFilters());

        // add header
        header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.add(tableSelect);
        header.add(filterButton);
        add(header);

        // add footer
        // TODO: implement buttons?
        footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.add(new JButton("Use As Custom Table"));
        footer.add(new JButton("Add Tuple To Table"));
        add(footer);
    }

    /**
     * Executes when opened
     */
    @Override
    public void open() {
        changeTable();
    }

    private void changeTable() {
        // reset
        removeAll();

        // get selected table name
        String tableName = (String) tableSelect.getSelectedItem();

        // if none then add back all but the table 
        if (tableName.equals("Select Table")) {
            add(header);
            add(footer);
            revalidate();
            repaint();
            return;
        }

        // get table and columns
        Database.Table table = database.getTable(tableName);
        List<Database.Column> columns = table.getColumns();

        // create an uneditable table
        // TODO: make table editable and reflect changes in database?
        DefaultTableModel tableModel =
            new DefaultTableModel(table.getColumnNames().toArray(), 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // get all tuples that satisfy the filters
        List<Database.Tuple> tuples = database.runQuery(table, filters);

        // add tuples to the table
        // TODO: add button for each tuple to remove it?
        for (Database.Tuple tuple : tuples) {
            // get column values
            String[] values = new String[columns.size()];
            for (int i = 0; i < columns.size(); i++) {
                values[i] = tuple.getValue(columns.get(i).getName());
            }

            // add as a row
            tableModel.addRow(values);
        }

        // create a graphical table
        JTable jTable = new JTable(tableModel);
        jTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // set column widths based on their names
        TableCellRenderer defaultHeader = jTable.getTableHeader().getDefaultRenderer();
        for (int i = 0; i < jTable.getColumnCount(); i++) {
            TableColumn col = jTable.getColumnModel().getColumn(i);
            TableCellRenderer renderer = col.getHeaderRenderer();
            if (renderer == null) renderer = defaultHeader;
            Component comp = renderer.getTableCellRendererComponent(
                jTable, col.getHeaderValue(), false, false, -1, i);
            col.setPreferredWidth(comp.getPreferredSize().width + 15);
        }

        // add UI elements back in order
        add(header);
        // enable scrolling for bigger tables
        add(new JScrollPane(jTable,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED));
        add(footer);
        revalidate();
        repaint();
    }

    /**
     * Opens a new window for setting filters.
     */
    private void openFilters() {
        // do not open when already open or an invalid table is selected
        if (filterMenu != null) return;
        if (tableSelect.getSelectedItem().equals("Select Table")) return;

        // open menu
        filterMenu = new FilterMenu();
        filterMenu.setLocationRelativeTo(this);
        filterMenu.setVisible(true);
    }
    
    private class FilterMenu extends JFrame {
        // UI elements
        private List<Field> fields;
        private JPanel panel;
        private JPanel footer;

        public FilterMenu() {
            // settings
            super("Filters");
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            fields = new ArrayList<Field>();

            // create main panel
            panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // get selected table
            Database.Table table =
                database.getTable((String) tableSelect.getSelectedItem());

            // add current filters to the UI
            for (int i = 0; i < filters.size(); i++) {
                Field field = new Field(table, i, filters.get(i));
                fields.add(field);
                panel.add(field);
            }

            // create footer
            footer = new JPanel(new FlowLayout(FlowLayout.CENTER));

            // button to add filters
            JButton addFilter = new JButton("Add Filter");
            addFilter.setAlignmentX(Component.CENTER_ALIGNMENT);
            footer.add(addFilter);
            addFilter.addActionListener(e -> {
                Field field = new Field(table, fields.size());
                fields.add(field);

                // fix order and add
                panel.remove(footer);
                panel.add(field);
                panel.add(footer);
                panel.revalidate();
                panel.repaint();

                // resize window as needed
                // TODO: implement scrolling for many filters
                pack();
            });

            // button to apply the filters
            JButton apply = new JButton("Apply");
            footer.add(apply);
            apply.addActionListener(e -> {
                filters.clear();
                for (Field field : fields) {
                    filters.add(field.getFilter());
                }
                changeTable();
            });

            panel.add(footer);
            add(panel);
            pack();

            // set the menu to null on close
            addWindowListener(new WindowListener() {
                @Override
                public void windowClosing(WindowEvent e) {
                    filterMenu = null;
                }
                @Override
                public void windowClosed(WindowEvent e) {}
                @Override
                public void windowOpened(WindowEvent e) {}
                @Override
                public void windowIconified(WindowEvent e) {}
                @Override
                public void windowDeiconified(WindowEvent e) {}
                @Override
                public void windowActivated(WindowEvent e) {}
                @Override
                public void windowDeactivated(WindowEvent e) {}
            });
        }

        /**
         * Removes a filter.
         * @param index the index of the filter to remove
         */
        private void removeField(int index) {
            panel.remove(fields.remove(index));
            panel.revalidate();
            panel.repaint();
            pack();
        }

        /**
         * Class that represents a graphical filter component.
         * Represented as [Attribute] [Operator (>, <, =, etc.)] [Value].
         */
        private class Field extends JPanel {
            // UI elements
            public JComboBox<String> columnSelect;
            public JComboBox<String> symbolSelect;
            public JTextField valueField;
            public JButton remove;
            
            /**
             * Constructs a Field.
             * @param table the table the filter applies to
             * @param index the index in the fields and filters lists
             */
            public Field(Database.Table table, int index) {
                super(new FlowLayout(FlowLayout.CENTER));

                // fill table options
                columnSelect = new JComboBox<String>(
                    table.getColumnNames().toArray(new String[0]));

                // possible operators
                symbolSelect = new JComboBox<String>(new String[]{
                    "=", "!=", "<", "<=", ">", ">="
                });
                valueField = new JTextField(15);

                // button to remove the filter
                remove = new JButton("X");
                remove.addActionListener(e -> removeField(index));

                // add to the field
                add(columnSelect);
                add(symbolSelect);
                add(valueField);
                add(remove);
            }
            
            /**
             * Constructs a Field with starting values.
             * @param table the table it applies to
             * @param index the index in the fields and filters lists
             * @param columnName the name of the attribute it applies to
             * @param symbol the mathematical operator
             * @param value  the right hand side of the operation
             */
            public Field(
                Database.Table table, int index, String columnName,
                String symbol, String value
            ) {
                this(table, index);
                columnSelect.setSelectedItem(columnName);
                symbolSelect.setSelectedItem(symbol);
                valueField.setText(value);
            }
            
            /**
             * Constructs a Field from a filter.
             * @param table  the table the filter applies to
             * @param index  the index in the fields and filters lists
             * @param filter the filter to create from
             */
            public Field(
                Database.Table table, int index, 
                Database.Filter filter
            ) {
                this(
                    table,
                    index,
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
}
