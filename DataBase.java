import java.util.HashMap;

public class DataBase {
    private HashMap<String, Table> tables = new HashMap<>();

    public static boolean safeState = true;

    public void createTable(String name, Table table){
        // Validate table name
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Table name cannot be null or empty");
        }

        // Check for table name conflicts
        if (tables.containsKey(name)) {
            throw new RuntimeException("Table '" + name + "' already exists");
        }

        // Validate that table has at least one column
        if (table.getColumns().isEmpty()) {
            throw new RuntimeException("Cannot create table '" + name + "' without any columns");
        }
        tables.put(name, table);
    }

    public Table getTable(String tableName){
        return tables.get(tableName);
    }

    public String deleteTable(String tableName){

        // Validate table name
        if (tableName == null || tableName.trim().isEmpty()) {
            return "Error: Table name cannot be null or empty";
        }

        // Check if table exists
        if (!tables.containsKey(tableName)) {
            return "Error: Table '" + tableName + "' does not exist";
        }

        if(safeState){
            return "Safe State is on. Turn it off to delete the table";
        }
        tables.remove(tableName);
        return "table " + tableName + " removed";
    }

    // Additional helper methods for better database management
    public boolean tableExists(String tableName) {
        return tables.containsKey(tableName);
    }

    public String[] getTableNames() {
        return tables.keySet().toArray(new String[0]);
    }

    public int getTableCount() {
        return tables.size();
    }

    public void setSafeState(boolean state) {
        safeState = state;
        System.out.println("Safe state " + (state ? "enabled" : "disabled"));
    }

    public boolean getSafeState() {
        return safeState;
    }
}
