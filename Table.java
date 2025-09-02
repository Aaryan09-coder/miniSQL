import java.util.*;

public class Table {

    private String name;
    private List<Columns> columns = new ArrayList<>();
    private List<Row> rows = new ArrayList<>();

    // B-Tree Indexes - Primary and Secondary
    // Type-specific indexes
    private Map<String, BTree<String, Row>> stringIndexes = new HashMap<>();
    private Map<String, BTree<Integer, Row>> integerIndexes = new HashMap<>();
    private Map<String, BTree<Double, Row>> doubleIndexes = new HashMap<>();

    private String primaryKeyColumn = null;

    // configuration
    private static final int BTREE_DEGREE = 3;

    public Table(String name){
        this.name = name;
    }

    public void addColumn(String name, Class<?> type, boolean isPrimary, boolean isNullable){

        // Check if column already exists
        if (getColumnByName(name) != null) {
            throw new RuntimeException("Column '" + name + "' already exists in table");
        }

        // Check if trying to add multiple primary keys
        if (isPrimary && primaryKeyColumn != null) {
            throw new RuntimeException("Table can only have one primary key. '" +
                    primaryKeyColumn + "' is already the primary key");
        }

        Columns column = new Columns(name, type, isPrimary, isNullable);
        columns.add(column);

        // Create appropriate B-Tree index based on type
        if(type == String.class){
            stringIndexes.put(name, new BTree<>(BTREE_DEGREE));
        }
        else if(type == Integer.class){
            integerIndexes.put(name, new BTree<>(BTREE_DEGREE));
        }
        else if (type == Double.class) {
            doubleIndexes.put(name, new BTree<>(BTREE_DEGREE));
        }

        if(isPrimary){
            this.primaryKeyColumn = name;
        }
    }

    public void insert(Map<String, Object> data){

        // Validate that all provided columns exist
        for (String columnName : data.keySet()) {
            if (getColumnByName(columnName) == null) {
                throw new RuntimeException("Column '" + columnName + "' does not exist in table '" + name + "'");
            }
        }

        Row row = new Row();

        // Validate and set attributes
        for(Columns column : columns){
            String columnName = column.getFieldName();
            Object value = data.get(columnName);

            // Null Validation
            if(value == null && !column.isNullable()){
                throw new RuntimeException("Column " + columnName + " cannot be null");
            }

            // Type Validation and Conversion
            if(value != null){
                value = convertAndValidateType(value, column.getType(), columnName);
            }

            // Primary key uniqueness
            if(column.isPrimary() && value != null){
                List<Row> existingRows = searchInIndex(columnName, value);
                if(!existingRows.isEmpty()){
                    throw new RuntimeException("Duplicate primary key: " + value);
                }
            }

            row.setAttributes(columnName, value);
        }

        // Add row to table
        rows.add(row);

        // Update all indexes
        updateIndexesForInsert(row);
    }

    private Object convertAndValidateType(Object value, Class<?> expectedType, String columnName) {
        if (expectedType.isInstance(value)) {
            return value;
        }

        // Try to convert common cases
        if (expectedType == Integer.class) {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            } else if (value instanceof String) {
                try {
                    return Integer.parseInt((String) value);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Cannot convert '" + value + "' to Integer for column " + columnName);
                }
            }
        } else if (expectedType == Double.class) {
            if (value instanceof Number) {
                return ((Number) value).doubleValue();
            } else if (value instanceof String) {
                try {
                    return Double.parseDouble((String) value);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Cannot convert '" + value + "' to Double for column " + columnName);
                }
            }
        } else if (expectedType == String.class) {
            return value.toString();
        }

        throw new RuntimeException("Invalid type for column " + columnName +
                ". Expected: " + expectedType.getSimpleName() +
                ", Got: " + value.getClass().getSimpleName());
    }

    @SuppressWarnings("unchecked")
    private List<Row> searchInIndex(String columnName, Object value){
        if(stringIndexes.containsKey(columnName) && value instanceof String){
            return stringIndexes.get(columnName).search((String) value);
        }
        else if(integerIndexes.containsKey(columnName) && value instanceof Integer){
            return integerIndexes.get(columnName).search((Integer) value);
        }
        else if(doubleIndexes.containsKey(columnName) && value instanceof Double){
            return doubleIndexes.get(columnName).search((Double) value);
        }

        return new ArrayList<>();
    }


    private void updateIndexesForInsert(Row row){
        for(Columns column : columns){
            String columnName = column.getFieldName();
            Object value = row.getValue(columnName);

            if(value != null){
                insertIntoIndex(columnName, value, row);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void insertIntoIndex(String columnName, Object value, Row row){
        if (stringIndexes.containsKey(columnName) && value instanceof String) {
            stringIndexes.get(columnName).insert((String) value, row);
        }
        else if (integerIndexes.containsKey(columnName) && value instanceof Integer) {
            integerIndexes.get(columnName).insert((Integer) value, row);
        }
        else if (doubleIndexes.containsKey(columnName) && value instanceof Double) {
            doubleIndexes.get(columnName).insert((Double) value, row);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Row> rangeSearchInIndex(String columnName, Object low, Object high){
        if(stringIndexes.containsKey(columnName) && low instanceof String && high instanceof String){
            return stringIndexes.get(columnName).rangeSearch((String) low, (String) high);
        }
        else if (integerIndexes.containsKey(columnName) && low instanceof Integer && high instanceof Integer) {
            return integerIndexes.get(columnName).rangeSearch((Integer) low, (Integer) high);
        }
        else if (doubleIndexes.containsKey(columnName) && low instanceof Double && high instanceof Double) {
            return doubleIndexes.get(columnName).rangeSearch((Double) low, (Double) high);
        }

        return new ArrayList<>();
    }

    public List<Row> findByColumnValue(String columnName, Object value){
        // First try to find using index
        List<Row> results = searchInIndex(columnName, value);
        if(!results.isEmpty()){
            return results;
        }

        // Fall back to linear search if no index found or type mismatch
        return linearSearch(columnName, value);
    }

    public List<Row> findByRange(String columnName, Object low, Object high){
        // First try to find using index
        List<Row> results = rangeSearchInIndex(columnName, low, high);
        if(!results.isEmpty()){
            return results;
        }

        // Fall back to linear search if no index found or type mismatch
        return linearRangeSearch(columnName, low, high);
    }

    private List<Row> linearSearch(String columnName, Object value) {
        List<Row> result = new ArrayList<>();
        for (Row row : rows) {
            Object rowValue = row.getValue(columnName);
            if (Objects.equals(rowValue, value)) {
                result.add(row);
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private List<Row> linearRangeSearch(String columnName, Object low, Object high) {
        List<Row> result = new ArrayList<>();
        for (Row row : rows) {
            Object rowValue = row.getValue(columnName);
            if (rowValue instanceof Comparable) {
                Comparable<Object> comp = (Comparable<Object>) rowValue;
                if (comp.compareTo(low) >= 0 && comp.compareTo(high) <= 0) {
                    result.add(row);
                }
            }
        }
        return result;
    }

    public void updateRow(Row row, Map<String, Object> updates) {
        // Validate that all update columns exist
        for (String columnName : updates.keySet()) {
            if (getColumnByName(columnName) == null) {
                throw new RuntimeException("Column '" + columnName + "' does not exist in table '" + name + "'");
            }
        }

        // Remove from indexes before updating
        removeFromIndexes(row);

        // Update row with type validation
        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String columnName = entry.getKey();
            Object value = entry.getValue();

            // Find column definition for validation
            Columns column = getColumnByName(columnName);
            if (column != null) {
                // Validate null constraints
                if (value == null && !column.isNullable()) {
                    throw new RuntimeException("Column " + columnName + " cannot be null");
                }

                // Validate and convert type
                if (value != null) {
                    value = convertAndValidateType(value, column.getType(), columnName);
                }

                // Check primary key uniqueness for updates
                if (column.isPrimary() && value != null) {
                    List<Row> existingRows = searchInIndex(columnName, value);
                    // Remove current row from existing rows check
                    existingRows.remove(row);
                    if (!existingRows.isEmpty()) {
                        throw new RuntimeException("Primary key constraint violation: " + value + " already exists");
                    }
                }
            }

            row.setAttributes(columnName, value);
        }

        // Re-add to indexes
        updateIndexesForInsert(row);
    }

    public boolean removeRow(Row row) {
        if (rows.remove(row)) {
            removeFromIndexes(row);
            return true;
        }
        return false;
    }

    private void removeFromIndexes(Row row) {
        // For now, rebuild all indexes (since B-Tree doesn't have delete)
        // In a production system, you'd implement delete in B-Tree
        rebuildAllIndexes();
    }

    private void rebuildAllIndexes(){
        // Clear all indexes
        for (String columnName : stringIndexes.keySet()) {
            stringIndexes.put(columnName, new BTree<>(BTREE_DEGREE));
        }
        for (String columnName : integerIndexes.keySet()) {
            integerIndexes.put(columnName, new BTree<>(BTREE_DEGREE));
        }
        for (String columnName : doubleIndexes.keySet()) {
            doubleIndexes.put(columnName, new BTree<>(BTREE_DEGREE));
        }

        // Re-populate all indexes
        for(Row row : rows){
            updateIndexesForInsert(row);
        }
    }

    public boolean hasIndex(String columnName){
        return stringIndexes.containsKey(columnName) ||
                integerIndexes.containsKey(columnName) ||
                doubleIndexes.containsKey(columnName);
    }

    public void showIndexes(){
        System.out.println("Indexes for table " + name + ":");
        Set<String> allIndexColumns = new HashSet<>();
        allIndexColumns.addAll(stringIndexes.keySet());
        allIndexColumns.addAll(integerIndexes.keySet());
        allIndexColumns.addAll(doubleIndexes.keySet());

        if (allIndexColumns.isEmpty()) {
            System.out.println("No indexes found");
            return;
        }

        for (String columnName : allIndexColumns) {
            String type = columnName.equals(primaryKeyColumn) ? " (PRIMARY KEY)" : " (SECONDARY)";
            System.out.println("- " + columnName + type);
        }
    }

    public void createIndex(String columnName) {
        // Validate column exists
        Columns column = getColumnByName(columnName);
        if (column == null) {
            System.out.println("Error: Column '" + columnName + "' does not exist in table '" + name + "'");
            return;
        }

        // Check if index already exists
        if (hasIndex(columnName)) {
            System.out.println("Error: Index already exists on column '" + columnName + "'");
            return;
        }

        Class<?> type = column.getType();

        if (type == String.class) {
            BTree<String, Row> index = new BTree<>(BTREE_DEGREE);
            populateStringIndex(index, columnName);
            stringIndexes.put(columnName, index);
        } else if (type == Integer.class) {
            BTree<Integer, Row> index = new BTree<>(BTREE_DEGREE);
            populateIntegerIndex(index, columnName);
            integerIndexes.put(columnName, index);
        } else if (type == Double.class) {
            BTree<Double, Row> index = new BTree<>(BTREE_DEGREE);
            populateDoubleIndex(index, columnName);
            doubleIndexes.put(columnName, index);
        } else {
            System.out.println("Error: Unsupported data type for indexing: " + type.getSimpleName());
            return;
        }

        System.out.println("Index created successfully on column: " + columnName);
    }

    public void dropIndex(String columnName) {
        // Validate column exists
        if (getColumnByName(columnName) == null) {
            System.out.println("Error: Column '" + columnName + "' does not exist in table '" + name + "'");
            return;
        }

        // Check if it's a primary key (shouldn't be dropped)
        if (columnName.equals(primaryKeyColumn)) {
            System.out.println("Error: Cannot drop index on primary key column '" + columnName + "'");
            return;
        }

        boolean removed = false;

        if (stringIndexes.containsKey(columnName)) {
            stringIndexes.remove(columnName);
            removed = true;
        } else if (integerIndexes.containsKey(columnName)) {
            integerIndexes.remove(columnName);
            removed = true;
        } else if (doubleIndexes.containsKey(columnName)) {
            doubleIndexes.remove(columnName);
            removed = true;
        }

        if (removed) {
            System.out.println("Index dropped successfully on column: " + columnName);
        } else {
            System.out.println("Error: No index found on column '" + columnName + "'");
        }
    }

    private void populateStringIndex(BTree<String, Row> index, String columnName) {
        for (Row row : rows) {
            Object value = row.getValue(columnName);
            if (value instanceof String) {
                index.insert((String) value, row);
            }
        }
    }

    private void populateIntegerIndex(BTree<Integer, Row> index, String columnName) {
        for (Row row : rows) {
            Object value = row.getValue(columnName);
            if (value instanceof Integer) {
                index.insert((Integer) value, row);
            }
        }
    }

    private void populateDoubleIndex(BTree<Double, Row> index, String columnName) {
        for (Row row : rows) {
            Object value = row.getValue(columnName);
            if (value instanceof Double) {
                index.insert((Double) value, row);
            }
        }
    }

    private Columns getColumnByName(String columnName) {
        for (Columns column : columns) {
            if (column.getFieldName().equals(columnName)) {
                return column;
            }
        }
        return null;
    }

    // Getter methods
    public List<Row> getRows() {
        return rows;
    }

    public String getName() {
        return name;
    }

    public List<Columns> getColumns() {
        return columns;
    }

    public String getPrimaryKeyColumn() {
        return primaryKeyColumn;
    }

    // Helper method to get column type
    public Class<?> getColumnType(String columnName) {
        Columns column = getColumnByName(columnName);
        return column != null ? column.getType() : null;
    }

    // Method to display table structure
    public void describe() {
        System.out.println("Table: " + name);
        System.out.println("Columns:");
        if (columns.isEmpty()) {
            System.out.println("  No columns defined");
        } else {
            for (Columns column : columns) {
                String nullable = column.isNullable() ? "NULL" : "NOT NULL";
                String primary = column.isPrimary() ? "PRIMARY KEY" : "";
                System.out.println("  " + column.getFieldName() + " " +
                        column.getType().getSimpleName() + " " +
                        nullable + " " + primary);
            }
        }
        System.out.println("Rows: " + rows.size());
    }

    // Method to get all unique values for a column (useful for testing)
    public Set<Object> getUniqueValues(String columnName) {
        Set<Object> uniqueValues = new HashSet<>();
        for (Row row : rows) {
            Object value = row.getValue(columnName);
            if (value != null) {
                uniqueValues.add(value);
            }
        }
        return uniqueValues;
    }
}
