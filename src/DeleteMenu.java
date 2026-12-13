import java.util.HashMap;

public class DeleteMenu extends ModifyMenu {
    public DeleteMenu(Database database) {
        init(database, "Delete");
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
        HashMap<String, String> keys = new HashMap<String, String>();

        // populate keys map
        for (ColumnField columnField : columnFields) {
            keys.put(columnField.column.getName(), 
                     columnField.inputField.getText().trim());
        }

        // delete the tuple
        database.deleteTuple(table, keys);
    }

    @Override
    protected void addColumns() {
        // get selected table
        String tableName = (String) tableComboBox.getSelectedItem();
        Database.Table table = database.getTable(tableName);

        for (Database.Column column : table.getPrimaryColumns()) {
            ColumnField columnField = new ColumnField(table, column);
            columnFields.add(columnField);
        }
    }
}
