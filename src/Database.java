import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/*
 * Class that represents a database.
 */
public class Database {
    // server connection information
    private String url;
    private String dbName;
    private String username;
    private String password;

    // connection object for running queries
    private Connection connection;

    private List<Table> tables;

    /**
     * Initializes the database from given information.
     * @param url      The url of the database server
     * @param dbName   The name of the database on the server
     * @param username The username of the user on the server
     * @param password The password of the user on the server
     */
    public Database(String url, String dbName, String username, String password) {
        this.url = url;
        this.dbName = dbName;
        this.username = username;
        this.password = password;
        tables = null;
    }
    
    /**
     * Initializes the database information from .env file.
     */
    public Database() {
        this(Env.get("DB_URL"),
             Env.get("DB_NAME"),
             Env.get("DB_USERNAME"),
             Env.get("DB_PASSWORD"));
    }
 
    /**
     * Connects to the database.
     * @return whether or not the connection was successful
     */
    public boolean connect() {
        try {
            connection = DriverManager.getConnection(
                url + dbName + "?", username, password);
            return populateTables();
        } catch (Exception e) {
            Util.showError("Connection failed");
            return false;
        }
    }
    
    /**
     * Disconnects from the databse.
     * @return whether or not the disconnect was successful
     */
    public boolean disconnect() {
        try {
            connection.close();
            tables = null;
            return true;
        } catch (Exception e) {
            Util.showError("Disconnect failed");
            return false;
        }
    }

    /**
     * Gets all tables and their attributes from the database.
     * Converts them into a Java represenation.
     */
    private Boolean populateTables() {
        try {
            tables = new ArrayList<Table>();

            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet resultTables = metaData.getTables(
                dbName, null, "%", new String[] {"TABLE"});
            while (resultTables.next()) {
                String tableName = resultTables.getString("TABLE_NAME");
                ArrayList<Column> tableColumns = new ArrayList<Column>();

                // get columns
                ResultSet resultColumns =
                    metaData.getColumns(dbName, null, tableName, "%");
                while (resultColumns.next()) {
                    Column column = new Column(
                        resultColumns.getString("COLUMN_NAME"),
                        resultColumns.getString("TYPE_NAME"),
                        resultColumns.getInt("COLUMN_SIZE"));
                    tableColumns.add(column);
                }

                // add to tables
                tables.add(new Table(tableName, tableColumns,
                    new ArrayList<Column>(), new HashMap<Column, Table>()));
            }

            // keys
            for (Table table : tables) {
                // primary keys
                ResultSet resultPrimary =
                    metaData.getPrimaryKeys(dbName, null, table.getName());
                while (resultPrimary.next()) {
                    Column primaryColumn = table.getColumn(
                        resultPrimary.getString("COLUMN_NAME"));
                    table.primaryColumns.add(primaryColumn);
                }

                // foreign keys
                ResultSet resultForeign =
                    metaData.getImportedKeys(dbName, null, table.getName());
                while (resultForeign.next()) {
                    Column column = table.getColumn(
                        resultForeign.getString("FKCOLUMN_NAME"));
                    Table foreignTable = getTable(
                        resultForeign.getString("PKTABLE_NAME"));
                    table.foreignMap.put(column, foreignTable);
                }
            }

            return true;
        } catch (Exception e) {
            Util.showError("Failed to get tables"); 
            tables = null;
            return false;
        }
    }

    /**
     * @return a list of all tables in the database
     */
    public List<Table> getTables() {
        if (tables == null) return null;
        return new ArrayList<Table>(tables);
    }

    /**
     * Runs a query with no parameters using prepared statements.
     * @param query the query to run
     * @return      the results set from the database
     * @throws SQLException
     */
    public ResultSet runQuery(String query) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(query);
        ResultSet results = stmt.executeQuery();
        return results;
    }
    
    /**
     * Creates a tuple.
     * @param table the table to insert the tuple into 
     * @param vars  a map that maps column names to their values
     */
    public void createTuple(Table table, Map<String, String> vars) {
        // get column names
        List<Column> columns = table.getColumns();
        List<String> columnNames = table.getColumnNames();

        // build the SQL statement
        StringBuilder sql = new StringBuilder("INSERT INTO ");
        sql.append(table.getName()).append(" (");
        sql.append(String.join(", ", columnNames));
        sql.append(") VALUES (");
        for (int i = 0; i < columns.size(); i++) {
            sql.append("?");
            if (i < columns.size() - 1) sql.append(", ");
        }
        sql.append(")");

        try {
            PreparedStatement stmt =
                connection.prepareStatement(sql.toString());

            for (int i = 0; i < columns.size(); i++) {
                Column column = columns.get(i);
                // value of the column as a string
                String stringValue = vars.get(column.getName());
                // query index (1 indexed)
                int index = i + 1;

                // set value according to its type
                setStmtValue(stmt, index, column, stringValue);
            }
            // execute the insertion
            Util.printPreparedStatement(stmt);
            stmt.executeUpdate();
        } catch(Exception e) {
            Util.showError(e);
        }
    }

    /**
     * Deletes a tuple.
     * @param table the table to delete the tuple from
     * @param keys  a map that maps primary column names to their values
     */
    public void deleteTuple(Table table, Map<String, String> keys) {
        // get primary column names
        List<Column> primaryColumns = table.getPrimaryColumns();

        // build the SQL statement
        StringBuilder sql = new StringBuilder("DELETE FROM ");
        sql.append(table.getName()).append(" WHERE ");
        for (int i = 0; i < primaryColumns.size(); i++) {
            Column primaryColumn = primaryColumns.get(i);
            sql.append(primaryColumn.getName()).append(" <=> ?");
            if (i < primaryColumns.size() - 1) sql.append(" AND ");
        }

        try {
            PreparedStatement stmt =
                connection.prepareStatement(sql.toString());

            for (int i = 0; i < primaryColumns.size(); i++) {
                Column primaryColumn = primaryColumns.get(i);
                // value of the column as a string
                String stringValue = keys.get(primaryColumn.getName());
                // query index (1 indexed)
                int index = i + 1;

                // set value according to its type
                setStmtValue(stmt, index, primaryColumn, stringValue);
            }
            // execute the insertion
            Util.printPreparedStatement(stmt);
            stmt.executeUpdate();
        } catch(Exception e) {
            Util.showError(e);
        }
    }

    /**
     * Updates a tuple.
     * @param table the table to update the tuple in
     * @param keys  a map that maps primary column names to their values
     * @param vars  a map that maps column names to their new values
     */
    public void updateTuple(
        Table table, Map<String, String> keys,
        Map<String, String> vars
    ) {
        // get primary column names
        List<Column> primaryColumns = table.getPrimaryColumns();
        List<Column> columns = table.getColumns();

        // build the SQL statement
        StringBuilder sql = new StringBuilder("UPDATE ");
        sql.append(table.getName()).append(" SET ");

        // fill in SET clause
        for (int i = 0; i < columns.size(); i++) {
            Column column = columns.get(i);
            if (vars.get(column.getName()) == null) continue;
            sql.append(column.getName()).append(" = ?");
            if (i < columns.size() - 1) sql.append(", ");
        }

        // remove extra
        if (sql.toString().endsWith(", "))
            sql.setLength(sql.length() - 2);

        sql.append(" WHERE ");

        // fill in keys
        for (int i = 0; i < primaryColumns.size(); i++) {
            Column primaryColumn = primaryColumns.get(i);
            sql.append(primaryColumn.getName()).append(" <=> ?");
            if (i < primaryColumns.size() - 1) sql.append(" AND ");
        }

        try {
            PreparedStatement stmt =
                connection.prepareStatement(sql.toString());


            // query index (1 indexed)
            int index = 1;

            for (int i = 0; i < columns.size(); i++) {
                Column column = columns.get(i);
                // value of the column as a string
                String stringValue = vars.get(column.getName());
                if (stringValue == null) continue;

                // set value according to its type
                setStmtValue(stmt, index++, column, stringValue);
            }

            for (int i = 0; i < primaryColumns.size(); i++) {
                Column primaryColumn = primaryColumns.get(i);
                // value of the column as a string
                String stringValue = keys.get(primaryColumn.getName());

                // set value according to its type
                setStmtValue(stmt, index++, primaryColumn, stringValue);
            }

            // execute the update
            Util.printPreparedStatement(stmt);
            stmt.executeUpdate();
        } catch(Exception e) {
            Util.showError(e);
        }
    }

    /**
     * Creates a query on a table with filters.
     * @param table   the table to run the query on
     * @param filters a list of filters to apply
     * @return the query as an SQL string (? in place of fields)
     */
    public String createQuery(Table table, List<Filter> filters) {
        StringBuilder query = new StringBuilder("SELECT * FROM ");
        query.append(table.getName());

        // convert filters to a WHERE clause
        if (filters != null && !filters.isEmpty()) {
            query.append(" WHERE");
            for (int i = 0; i < filters.size(); i++) {
                Filter filter = filters.get(i);
                String symbol = filter.getSymbol();

                query.append(" ");
                if (symbol.equals("!=")) query.append("NOT ");
                
                query.append(filter.getColumnName()).append(" ");

                if (symbol.equals("!=") || symbol.equals("="))
                    query.append("<=>");
                else query.append(symbol);
                query.append(" ?");

                if (i != filters.size() - 1) query.append(" AND");
            }
        }

        return query.toString();
    }

    /**
     * Creates a prepared statement on a table with filters.
     * @param tables  the table to run the query on
     * @param filters a list of filters to apply
     * @return the prepared statement for the query
     */
    public PreparedStatement createStatement(
        Table table, List<Filter> filters
    ) {
        try {
            PreparedStatement stmt = 
                connection.prepareStatement(createQuery(table, filters));

            // fill in WHERE clause values
            for (int i = 0; i < filters.size(); i++) {
                // get filter and respective column
                Filter filter = filters.get(i);
                Column column = table.getColumn(filter.columnName);
                
                // set value according to its type
                setStmtValue(stmt, i + 1, column, filter.getValue());
            }

            return stmt;
        } catch(Exception e) {
            Util.showError(e);
            return null;
        }
    }

    /**
     * Runs a query.
     * @param sql       the sql of the query
     * @param types     the types associated with each '?' in sql
     * @param strValues the values associated with each '?' in sql as strings
     * @return a list of all returned tuples
     */
    public AdvancedQueryResult runAdvancedQuery(
        String sql, List<String> types, List<String> strValues
    ) {
        try {
            // tuple list to return
            ArrayList<Tuple> tuples = new ArrayList<Tuple>();

            PreparedStatement stmt = connection.prepareStatement(sql);

            for (int i = 0; i < types.size(); i++) {
                String type = types.get(i);
                String value = strValues.get(i).trim();

                if (type.equals("Integer")) {
                    if (value.isEmpty()) value = "0";
                    stmt.setInt(i + 1, Integer.parseInt(value));
                } else if (type.equals("Decimal")) {
                    if (value.isEmpty()) value = "0";
                    stmt.setDouble(i + 1, Double.parseDouble(value));
                } else if (type.equals("True/False")) {
                    if (value.equals("True")) stmt.setBoolean(i + 1, true);
                    else stmt.setBoolean(i + 1, false);
                } else stmt.setString(i + 1, value);
            }

            // run the query
            Util.printPreparedStatement(stmt);
            ResultSet results = stmt.executeQuery();

            ArrayList<Column> columns = new ArrayList<>();
            ResultSetMetaData metaData = results.getMetaData();
            for (int i = 1; i <= metaData.getColumnCount(); i++) {
                Column column = new Column(
                    metaData.getColumnLabel(i),
                    metaData.getColumnTypeName(i),
                    metaData.getPrecision(i)
                );
                columns.add(column);
            }

            while (results.next()) {
                HashMap<String, String> values = new HashMap<String, String>();

                // for each column
                for (Column column : columns) {
                    // add it to the values of the tuple
                    String name = column.getName();
                    String value = results.getString(name);
                    values.put(name, value);
                }

                // add the tuple to the list
                tuples.add(new Tuple(null, values));
            }
            
            return new AdvancedQueryResult(tuples, columns);
        } catch(Exception e) {
            Util.showError(e);
            return null;
        }
    }

    /**
     * Runs a query on a table with filters.
     * @param table   the table to run the query on
     * @param filters a list of filters to apply
     * @return a list of all returned tuples
     */
    public List<Tuple> runQuery(Table table, List<Filter> filters) {
        try {
            // tuple list to return
            ArrayList<Tuple> tuples = new ArrayList<Tuple>();

            // get the statement
            PreparedStatement stmt = createStatement(table, filters);

            // run the query
            Util.printPreparedStatement(stmt);
            ResultSet results = stmt.executeQuery();

            while (results.next()) {
                HashMap<String, String> values = new HashMap<String, String>();

                // for each column
                for (Column column : table.getColumns()) {
                    // add it to the values of the tuple
                    String name = column.getName();
                    String value = results.getString(name);
                    values.put(name, value);
                }

                // add the tuple to the list
                tuples.add(new Tuple(table, values));
            }
            return tuples;
        } catch(Exception e) {
            Util.showError(e);
            return null;
        }
    }

    /**
     * Sets a value in a statement.
     * @param stmt   the statement
     * @param index  the index of the '?' to replace
     * @param column the database column the value belongs to
     * @param value  the value as a string to convert to its proper type
     */
    private void setStmtValue(
        PreparedStatement stmt, int index,
        Column column, String value
    ) {
        try {
            // handle empty inputs (set as NULL if allowed, or skip)
            if (value == null || value.isEmpty()) {
                stmt.setNull(index, java.sql.Types.NULL);
                return;
            }
            // set based on data type
            String type = Util.getFriendlyType(column.getType().toUpperCase());
            if (type.equals("Integer")) 
                stmt.setInt(index, Integer.parseInt(value));
            else if (type.equals("Decimal"))
                stmt.setDouble(index, Double.parseDouble(value));
            else if (type.equals("True/False")) {
                if (value.equals("True"))
                    stmt.setBoolean(index, true);
                else if (value.equals("False"))
                    stmt.setBoolean(index, false);
                else stmt.setNull(index, java.sql.Types.NULL);
            } else stmt.setString(index, value);
        } catch (Exception e) {
            Util.showError(e);
            // "Typecast failed: (" + value + " -> " + column.getType());
            e.printStackTrace();
        }
    }

    /**
     * Creates a new table based on multiple tables joined on keys.
     * The name is the SQL with JOIN and ON clauses.
     * The columns are renamed to <TableName>.<ColumnName>
     * @param tables the list of tables to join
     */
    public Table joinTables(List<Table> tables) {
        // initialze table attributes
        StringBuilder name = new StringBuilder();
        ArrayList<Column> columns = new ArrayList<>();

        // fill JOIN clauses
        for (int i = 0; i < tables.size(); i++) {
            Table table = tables.get(i);
            name.append(table.getName());
            if (i < tables.size() - 1) name.append(" JOIN ");
        }
        if (tables.size() != 1) name.append(" ON ");

        HashMap<String, String> joins = new HashMap<>();

        // fill ON clause
        for (int i = 0; i < tables.size(); i++) {
            Table a = tables.get(i);
            List<Column> afc = a.getForeignColumns();

            for (int j = 0; j < tables.size(); j++) {
                if (i == j) continue;
                Table b = tables.get(j);
                List<Column> bpc = b.getPrimaryColumns();

                // join each foreign key with its primary key, if it exists
                for (Column foreignColumn : afc) {
                    for (Column primaryColumn : bpc) {
                        if (!foreignColumn.getName().equals(
                             primaryColumn.getName())) continue;
                        
                        // get new names
                        String col1 = a.getName() + "." + foreignColumn.getName();
                        String col2 = b.getName() + "." + foreignColumn.getName();

                        // only add if not already added in reverse
                        String o1 = joins.get(col1);
                        String o2 = joins.get(col2);
                        if (o1 != null && o1.equals(col2)) continue;
                        if (o2 != null && o2.equals(col1)) continue;
                        joins.put(col1, col2);

                        // add
                        name.append(col1)
                            .append(" = ")
                            .append(col2)
                            .append(" AND ");
                    }
                }
            }
        }

        // remove extra
        if (name.toString().endsWith(" AND "))
            name.setLength(name.length() - 5);
        if (name.toString().endsWith(" ON "))
            name.setLength(name.length() - 4);

        // add new columns
        for (Table table : tables) {
            for (Column column : table.getColumns()) {
                columns.add(new Column(
                    table.getName() + "." + column.getName(),
                    column.getType(),
                    column.getSize()));
            }
        }

        return new Table(name.toString(), columns,
            new ArrayList<>(), new HashMap<>());
    }

    /**
     * Returns a table based on its name.
     * @param tableName the name of the table
     * @return the table
     */
    public Table getTable(String tableName) {
        for (Table table : tables) {
            if (table.getName().equals(tableName)) return table;
        }
        return null;
    }

    public class AdvancedQueryResult {
        public List<Tuple> tuples;
        public List<Column> columns;

        public AdvancedQueryResult(List<Tuple> tuples, List<Column> columns) {
            this.tuples = tuples;
            this.columns = columns;
        }
    }

    /**
     * Class that represents a filter on an attribute.
     */
    public class Filter {
        // attribute
        private String columnName;
        // operator
        private String symbol;
        // right hand side
        private String value;

        /**
         * Constructs a Filter with starting values.
         * @param columnName the name of the attribute
         * @param symbol     the mathematical operator
         * @param value      the right hand side of expression
         */
        public Filter(String columnName, String symbol, String value) {
            this.columnName = columnName; 
            this.symbol = symbol; 
            this.value = value; 
        }

        /**
         * @return the column name
         */
        public String getColumnName() {
            return columnName;
        }

        /**
         * @return the symbol
         */
        public String getSymbol() {
            return symbol;
        }

        /**
         * @return the value
         */
        public String getValue() {
            return value;
        }

        /**
         * @param columnName the new column name
         */
        public void setColumnName(String columnName) { 
            this.columnName = columnName; 
        }

        /**
         * @param symbol the new symbol
         */
        public void setSymbol(String symbol) { 
            this.symbol = symbol; 
        }

        /**
         * @param value the new value
         */
        public void setValue(String value) { 
            this.value = value; 
        }
    }

    /**
     * Class that represents a tuple in a table.
     */
    public class Tuple {
        // the table it belongs to
        private Table table;
        // its values mapped from the name to its value
        private Map<String, String> values;

        /**
         * Constructs a Tuple.
         * @param table the table it belongs to
         */
        public Tuple(Table table) {
            this(table, new HashMap<String, String>());
        }

        /**
         * Constructs a Tuple.
         * @param table  the table it belongs to
         * @param values a map of attribute names to their values
         */
        public Tuple(Table table, Map<String, String> values) {
            this.table = table;
            this.values = values;
        }

        /**
         * @param column to get the value for
         * @return the value of the column
         */
        public String getValue(Column column) {
            return getValue(column.getName());
        }

        /**
         * @param columnName the name of the column to get the value for
         * @return the value of the column
         */
        public String getValue(String columnName) {
            return values.get(columnName);
        }

        /**
         * @return the table it belongs to
         */
        public Table getTable() {
            return table;
        }
    }

    /**
     * Represents a table in the database.
     */
    public class Table {
        // table name
        private String name;
        // all attributes in the table
        private List<Column> columns;
        // the primary keys of the table
        private List<Column> primaryColumns;
        // all foreign keys in the table, and the table they belong to
        private Map<Column, Table> foreignMap;

        /**
         * Constructs a Table.
         * @param name    the name of the table
         * @param columns a list of all columns in the table
         */
        public Table(
            String name, List<Column> columns,
            List<Column> primaryColumns, Map<Column, Table> foreignMap
        ) {
            this.name = name;
            this.columns = columns;
            this.primaryColumns = primaryColumns;
            this.foreignMap = foreignMap;
        }

        /**
         * @return whether two tables are equal
         */
        @Override
        public boolean equals(Object other) {
            if (other == null) return false;
            if (other instanceof Table table)
                return name.equals(table.getName());
            return false;
        }

        /**
         * @return the name of the table
         */
        public String getName() { return name; }
        
        /**
         * @return a list of all columns in the table
         */
        public List<Column> getColumns() {
            return new ArrayList<Column>(columns);
        }

        /**
         * @return a list of all of the names of the columns in the table
         */
        public List<String> getColumnNames() {
            ArrayList<String> columnNames =
                new ArrayList<String>(columns.size());
            for (Column column : columns) {
                columnNames.add(column.getName());
            }
            return columnNames;
        }

        /** 
         * Returns a column based on its name.
         * @param columnName the name of the column
         * @return the column
         */
        public Column getColumn(String columnName) {
            for (Column column : columns) {
                if (column.getName().equals(columnName)) return column;
            }
            return null;
        }

        /**
         * @return a list of all columns of primary keys
         */
        public List<Column> getPrimaryColumns() {
            return new ArrayList<Column>(primaryColumns);
        }

        /**
         * @return a list of all columns of foreign keys
         */
        public List<Column> getForeignColumns() {
            return new ArrayList<Column>(foreignMap.keySet());
        }

        /**
         * @return the table a foreign key belongs to
         */
        public Table getForeignTable(Column foreignColumn) {
            return foreignMap.get(foreignColumn);
        }
    }

    /**
     * Represents an attribute in a database table.
     */
    public class Column {
        // name of the attribute
        private String name;
        // data type of the attribute
        private String type;
        // column size of the attribute
        private int size;

        /**
         * Constructs a Column.
         * @param name the name of the column
         * @param type the data type of the Column
         * @param size the size of the column
         */
        public Column(String name, String type, int size) {
            this.name = name;
            this.type = type;
            this.size = size;
        }

        /** @return the name of the column */
        public String getName() { return name; }

        /** @return the data type of the column */
        public String getType() { return type; }

        /** @return the size of the column */
        public int getSize() { return size; }
    }
}
