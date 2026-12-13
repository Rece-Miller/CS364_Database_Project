import java.util.HashMap;

public class CreateMenu extends ModifyMenu {
    public CreateMenu(Database database) {
        init(database, "Create");
    }

    @Override
    protected void submit() {
        if (sanitizeFields()) {
            Util.showInvalidInput(this);
            return;
        };

        // get selected table
        String tableName = (String) tableComboBox.getSelectedItem();
        Database.Table table = database.getTable(tableName);

        // variable map
        HashMap<String, String> vars = new HashMap<String, String>();

        // populate variable map
        for (ColumnField columnField : columnFields) {
            vars.put(columnField.column.getName(), 
                     columnField.inputField.getText().trim());
        }

        // create the tuple
        database.createTuple(table, vars);
    }

    @Override
    protected void addColumns() {
        // get selected table
        String tableName = (String) tableComboBox.getSelectedItem();
        Database.Table table = database.getTable(tableName);

        for (Database.Column column : table.getColumns()) {
            ColumnField columnField = new ColumnField(table, column);
            columnFields.add(columnField);
        }
    }
}
