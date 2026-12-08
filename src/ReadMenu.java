import javax.swing.*;
import javax.swing.table.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * A menu used for creating tuples in the database.
 */
public class ReadMenu extends MenuPanel {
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
            filterMenu.setVisible(false);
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

        filterMenu = new FilterMenu(database);
        filterMenu.addApplyListener(e -> {
            filters = filterMenu.getFilters();
            changeTable();
        });
    }

    /**
     * Executes when opened.
     */
    @Override
    public void open() {
        changeTable();
    }

    /**
     * Handles the logic for the selected table changing.
     */
    private void changeTable() {
        // reset
        removeAll();
        
        // get selected table name
        String tableName = (String) tableSelect.getSelectedItem();
        filterMenu.setTable(database.getTable(tableName));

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
        if (filterMenu.isVisible()) return;
        String tableName = (String) tableSelect.getSelectedItem();
        if (tableName.equals("Select Table")) return;

        // open menu
        filterMenu.setLocationRelativeTo(this);
        filterMenu.setVisible(true);
    }
}
