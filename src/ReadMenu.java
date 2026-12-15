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
    private AdvancedQueries advancedQueries;

    // filter information
    private FilterMenu filterMenu;
    private List<Database.Filter> filters;

    // table information
    private TableMenu tableMenu;

    /**
     * Constructs the read menu.
     */
    public ReadMenu(Database database) {
        this.database = database;
        // set style
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header = new JPanel(new FlowLayout(FlowLayout.CENTER));

        // table menu
        JButton tableButton = new JButton("Tables");
        tableButton.addActionListener(e -> openTables());
        tableMenu = new TableMenu(database);
        tableMenu.addApplyListener(e -> {
            changeTable();
            tableMenu.setVisible(false);
        });

        // filter menu
        JButton filterButton = new JButton("Filters");
        filters = new ArrayList<Database.Filter>();
        filterButton.addActionListener(e -> openFilters());
        filterMenu = new FilterMenu(database);
        filterMenu.addApplyListener(e -> {
            System.out.println(filterMenu.isValidInputs());
            if (!filterMenu.isValidInputs()) return;
            filters = filterMenu.getFilters();
            changeTable();
            filterMenu.setVisible(false);
        });

        // add header
        header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.add(tableButton);
        header.add(filterButton);
        add(header);

        // add footer
        advancedQueries = new AdvancedQueries(database);
        advancedQueries.addListener(e ->  {
            tableMenu.clearTable();
            advancedQueryTable();
        });
        add(advancedQueries);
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
        
        // get selected table
        Database.Table table = tableMenu.getTable();
        if (filterMenu.setTable(table)) filters.clear();

        // if none then add back all but the table 
        if (table == null) {
            add(header);
            add(advancedQueries);
            revalidate();
            repaint();
            return;
        }

        // get all tuples that satisfy the filters
        List<Database.Tuple> tuples = database.runQuery(table, filters);

        // add UI elements back in order
        add(header);

        addGraphicalTable(tuples, table.getColumns());

        add(advancedQueries);
        revalidate();
        repaint();
    }

    private void advancedQueryTable() {
        // get all tuples that satisfy the filters
        List<Database.Tuple> tuples = advancedQueries.getTuples();
        if (tuples == null) return;

        // get all columns in returned table
        List<Database.Column> columns = advancedQueries.getColumns();
        if (columns == null) return;

        // reset
        removeAll();

        // add UI elements back in order
        add(header);

        addGraphicalTable(tuples, columns);

        add(advancedQueries);
        revalidate();
        repaint();

        advancedQueries.clear();
    }

    private void addGraphicalTable(
        List<Database.Tuple> tuples,
        List<Database.Column> columns
    ) {
        List<String> names = new ArrayList<>();
        for (Database.Column column : columns) {
            names.add(column.getName());
        }

        // create an uneditable table
        DefaultTableModel tableModel =
            new DefaultTableModel(names.toArray(), 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // add tuples to the table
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

        // enable scrolling for bigger tables
        add(new JScrollPane(jTable,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED));
    }

    /**
     * Opens a new window for setting filters.
     */
    private void openFilters() {
        // do not open when already open or an invalid table is selected
        if (filterMenu.isVisible()) return;
        Database.Table table = tableMenu.getTable();
        if (table == null) return;

        // open menu
        filterMenu.setTable(table);
        filterMenu.pack();
        filterMenu.setLocationRelativeTo(this);
        filterMenu.setVisible(true);
    }

    /**
     * Opens a new window for choosing tables.
     */
    private void openTables() {
        // do not open when already open
        if (tableMenu.isVisible()) return;

        // open menu
        tableMenu.pack();
        tableMenu.setLocationRelativeTo(this);
        tableMenu.setVisible(true);
    }
}
