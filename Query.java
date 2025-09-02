import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Query {

    private DataBase dataBase;

    public Query(DataBase database){
        this.dataBase = database;
    }

    public void execute(String sql){
        sql = sql.trim().replace("\\s+", " ");

        String upperSql = sql.toUpperCase();

        if(upperSql.startsWith("INSERT INTO")){
            handleInsert(sql);
        }
        else if(upperSql.startsWith("SELECT")){
            handleSelect(sql);
        }
        else if(upperSql.startsWith("UPDATE")){
            handleUpdate(sql);
        }
        else if(upperSql.startsWith("DELETE")){
            handleDelete(sql);
        }
        else if(upperSql.startsWith("CREATE TABLE")){
            handleCreateTable(sql);
        }
        else if(upperSql.startsWith("CREATE INDEX")){
            handleCreateIndex(sql);
        }
        else if(upperSql.startsWith("DROP INDEX")){
            handleDropIndex(sql);
        }
        else if(upperSql.startsWith("DESCRIBE") || upperSql.startsWith("DESC")){
            handleDescribe(sql);
        }
        else {
            System.out.println("Unsupported SQL command: " + sql);
        }
    }

    // INSERT QUERY
    private void handleInsert(String sql){
        try{
            Pattern pattern = Pattern.compile(
                    "INSERT INTO\\s+(\\w+)\\s*\\(([^)]+)\\)\\s*VALUES\\s*\\(([^)]+)\\)",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if(!matcher.find()){
                System.out.println("Invalid INSERT statement");
                return;
            }

            String tableName = matcher.group(1);
            String columnStr = matcher.group(2);
            String valueStr = matcher.group(3);

            Table table = dataBase.getTable(tableName);
            if(table == null){
                System.out.println("Table not found: " + tableName);
                return;
            }

            String[] columns = parseCSV(columnStr);
            String[] values = parseCSV(valueStr);

            if(columns.length != values.length){
                System.out.println("Column count doesn't match value count");
                return;
            }

            // Create data map
            Map<String, Object> data = new HashMap<>();
            for(int i=0; i<columns.length; i++){
                String columnName = columns[i].trim();
                Object value = parseValue(values[i].trim());
                data.put(columnName, value);
            }

            table.insert(data);
            System.out.println("Row inserted into " + tableName);
        }
        catch (Exception e){
            System.out.println("Error inserting row: " + e.getMessage());
        }
    }

    // SELECT QUERY
    private void handleSelect(String sql){
        try{
            // Basic SELECT parser
            // SELECT column1, column2 FROM table WHERE condition
            Pattern pattern = Pattern.compile(
                    "SELECT\\s+(.+?)\\s+FROM\\s+(\\w+)(?:\\s+WHERE\\s+(.+))?",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if(!matcher.find()){
                System.out.println("Invalid SELECT syntax: " + sql);
                return;
            }

            String columnStr = matcher.group(1).trim();
            String tableName = matcher.group(2);
            String whereClause = matcher.group(3);

            Table table = dataBase.getTable(tableName);
            if(table == null){
                System.out.println("Table not found: " + tableName);
                return;
            }

            List<Row> resultRows = table.getRows();

            // Apply WHERE clause if present
            if(whereClause != null){
                resultRows = applyWhereClause(table, resultRows, whereClause);
            }

            // Apply column selection
            if("*".equals(columnStr)){
                displayResults(resultRows, null);
            }else{
                String[] selectedColumns = parseCSV(columnStr);
                displayResults(resultRows, selectedColumns);
            }
        }
        catch (Exception e){
            System.out.println("Error executing SELECT: " + e.getMessage());
        }
    }

    private void handleUpdate(String sql){
        try{
            Pattern pattern = Pattern.compile(
                    "UPDATE\\s+(\\w+)\\s+SET\\s+(.+?)(?:\\s+WHERE\\s+(.+))?",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if(!matcher.find()){
                System.out.println("Invalid UPDATE syntax: " + sql);
                return;
            }

            String tableName = matcher.group(1);
            String setClause = matcher.group(2);
            String whereClause = matcher.group(3);

            Table table = dataBase.getTable(tableName);
            if (table == null) {
                System.out.println("Table not found: " + tableName);
                return;
            }

            // Parse SET clause
            Map<String, Object> updates = parseSetClause(setClause);

            List<Row> rows = table.getRows();
            List<Row> targetRows = rows;

            // Apply WHERE clause if present
            if (whereClause != null) {
                targetRows = applyWhereClause(table, rows, whereClause);
            }

            for(Row row : targetRows){
                table.updateRow(row, updates);
            }

            System.out.println("Updated " + targetRows.size() + " rows in " + tableName);
        }
        catch (Exception e){
            System.out.println("Error executing UPDATE: " + e.getMessage());
        }
    }

    private void handleDelete(String sql){
        try{
            Pattern pattern = Pattern.compile(
                    "DELETE\\s+FROM\\s+(\\w+)(?:\\s+WHERE\\s+(.+))?",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if(!matcher.find()){
                System.out.println("Invalid DELETE syntax: " + sql);
                return;
            }

            String tableName = matcher.group(1);
            String whereClause = matcher.group(2);

            Table table = dataBase.getTable(tableName);
            if (table == null) {
                System.out.println("Table not found: " + tableName);
                return;
            }

            List<Row> allRows = table.getRows();
            List<Row> rowsToDelete;

            // Apply WHERE clause if present
            if (whereClause != null) {
                rowsToDelete = applyWhereClause(table, allRows, whereClause);
            } else {
                rowsToDelete = new ArrayList<>(allRows);
            }

            // Remove rows
            int deletedCount = 0;
            for (Row row : rowsToDelete) {
                if (table.removeRow(row)) {
                    deletedCount++;
                }
            }

            System.out.println("Deleted " + deletedCount + " rows from " + tableName);
        }
        catch (Exception e) {
            System.out.println("Error executing DELETE: " + e.getMessage());
        }
    }


    private void handleCreateTable(String sql){
        try{
            // FIXED: Better regex pattern that handles nested parentheses
            Pattern pattern = Pattern.compile(
                    "CREATE\\s+TABLE\\s+(\\w+)\\s*\\((.*)\\)\\s*$",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if (!matcher.find()) {
                System.out.println("Invalid CREATE TABLE syntax: " + sql);
                return;
            }

            String tableName = matcher.group(1);
            String columnsStr = matcher.group(2);

            Table table = new Table(tableName);

            // FIXED: Better parsing that handles parentheses in column definitions
            String[] columnDefs = parseColumnDefinitions(columnsStr);
            for(String columnDef : columnDefs){
                parseColumnDefinition(table, columnDef.trim());
            }

            dataBase.createTable(tableName, table);
            System.out.println("Table '" + tableName + "' created successfully");
        }
        catch (Exception e){
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    private void handleCreateIndex(String sql) {
        try {
            Pattern pattern = Pattern.compile(
                    "CREATE\\s+INDEX\\s+(?:(\\w+)\\s+)?ON\\s+(\\w+)\\s*\\(([^)]+)\\)",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if (!matcher.find()) {
                System.out.println("Invalid CREATE INDEX syntax: " + sql);
                return;
            }

            String indexName = matcher.group(1); // Optional index name
            String tableName = matcher.group(2);
            String columnName = matcher.group(3).trim();

            Table table = dataBase.getTable(tableName);
            if (table == null) {
                System.out.println("Table not found: " + tableName);
                return;
            }

            table.createIndex(columnName);
        } catch (Exception e) {
            System.out.println("Error creating index: " + e.getMessage());
        }
    }

    private void handleDropIndex(String sql) {
        try {
            Pattern pattern = Pattern.compile(
                    "DROP\\s+INDEX\\s+(\\w+)\\s+ON\\s+(\\w+)",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if (!matcher.find()) {
                System.out.println("Invalid DROP INDEX syntax: " + sql);
                return;
            }

            String columnName = matcher.group(1);
            String tableName = matcher.group(2);

            Table table = dataBase.getTable(tableName);
            if (table == null) {
                System.out.println("Table not found: " + tableName);
                return;
            }

            table.dropIndex(columnName);
        } catch (Exception e) {
            System.out.println("Error dropping index: " + e.getMessage());
        }
    }

    private void handleDescribe(String sql) {
        try {
            Pattern pattern = Pattern.compile(
                    "(?:DESCRIBE|DESC)\\s+(\\w+)",
                    Pattern.CASE_INSENSITIVE
            );

            Matcher matcher = pattern.matcher(sql);
            if (!matcher.find()) {
                System.out.println("Invalid DESCRIBE syntax: " + sql);
                return;
            }

            String tableName = matcher.group(1);
            Table table = dataBase.getTable(tableName);
            if (table == null) {
                System.out.println("Table not found: " + tableName);
                return;
            }

            table.describe();
            table.showIndexes();
        } catch (Exception e) {
            System.out.println("Error describing table: " + e.getMessage());
        }
    }

    // helper methods
    private String[] parseCSV(String csvString) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (char c : csvString.toCharArray()) {
            if (c == '\'' || c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }

        result.add(current.toString().trim());

        return result.toArray(new String[0]);
    }

    public Object parseValue(String valueStr){
        if(valueStr.startsWith("'") && valueStr.endsWith("'") ||
                valueStr.startsWith("\"") && valueStr.endsWith("\"")){
            return valueStr.substring(1, valueStr.length()-1);
        }

        if(valueStr.equalsIgnoreCase("null")){
            return null;
        }

        try {
            if (valueStr.contains(".")) {
                return Double.parseDouble(valueStr);
            } else {
                return Integer.parseInt(valueStr);
            }
        } catch (NumberFormatException e) {
            // Return as string if not a number
            return valueStr;
        }
    }

    private List<Row> applyWhereClause(Table table, List<Row> rows, String whereClause) {
        List<Row> result = new ArrayList<>();

        // Enhanced WHERE parser - handles =, >, <, >=, <=
        whereClause = whereClause.trim();

        String operator = null;
        String[] operators = {">=", "<=", "!=", "=", ">", "<"};

        for (String op : operators) {
            if (whereClause.contains(op)) {
                operator = op;
                break;
            }
        }

        if (operator == null) {
            System.out.println("Unsupported WHERE clause: " + whereClause);
            return rows;
        }

        String[] parts = whereClause.split(Pattern.quote(operator));
        if (parts.length != 2) {
            System.out.println("Invalid WHERE clause format: " + whereClause);
            return rows;
        }

        String columnName = parts[0].trim();
        Object targetValue = parseValue(parts[1].trim());

        // Try to use index for equality searches
        if ("=".equals(operator)) {
            List<Row> indexResult = table.findByColumnValue(columnName, targetValue);
            if (!indexResult.isEmpty()) {
                return indexResult;
            }
        }

        // Fall back to linear search for all operations
        for (Row row : rows) {
            Object rowValue = row.getValue(columnName);
            if (matchesCondition(rowValue, operator, targetValue)) {
                result.add(row);
            }
        }

        return result;
    }

    @SuppressWarnings("unchecked")
    private boolean matchesCondition(Object rowValue, String operator, Object targetValue) {
        if (rowValue == null || targetValue == null) {
            return "=".equals(operator) && Objects.equals(rowValue, targetValue);
        }

        switch (operator) {
            case "=":
                return Objects.equals(rowValue, targetValue);
            case "!=":
                return !Objects.equals(rowValue, targetValue);
            case ">":
                if (rowValue instanceof Comparable && targetValue instanceof Comparable) {
                    return ((Comparable<Object>) rowValue).compareTo(targetValue) > 0;
                }
                break;
            case "<":
                if (rowValue instanceof Comparable && targetValue instanceof Comparable) {
                    return ((Comparable<Object>) rowValue).compareTo(targetValue) < 0;
                }
                break;
            case ">=":
                if (rowValue instanceof Comparable && targetValue instanceof Comparable) {
                    return ((Comparable<Object>) rowValue).compareTo(targetValue) >= 0;
                }
                break;
            case "<=":
                if (rowValue instanceof Comparable && targetValue instanceof Comparable) {
                    return ((Comparable<Object>) rowValue).compareTo(targetValue) <= 0;
                }
                break;
        }
        return false;
    }

    private void displayResults(List<Row> rows, String[] selectedColumns) {
        if(rows.isEmpty()){
            System.out.println("No rows found");
            return;
        }

        System.out.println("Results (" + rows.size() + " rows):");

        for(Row row : rows){
            if(selectedColumns == null){
                System.out.println(row);
            }else{
                Map<String, Object> selectedData = new HashMap<>();
                for(String column : selectedColumns){
                    selectedData.put(column.trim(), row.getValue(column.trim()));
                }
                System.out.println(selectedData);
            }
        }
    }

    private Map<String, Object> parseSetClause(String setClause){
        Map<String, Object> updates = new HashMap<>();
        String[] assignments = setClause.split(",");

        for(String assignment : assignments){
            String[] parts = assignment.split("=");
            if(parts.length == 2){
                String column = parts[0].trim();
                Object value = parseValue(parts[1].trim());
                updates.put(column, value);
            }
        }

        return updates;
    }

    // Helper method to properly parse column definitions
    private String[] parseColumnDefinitions(String columnsStr) {
        List<String> columnDefs = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int parenDepth = 0;

        for (char c : columnsStr.toCharArray()) {
            if (c == '(') {
                parenDepth++;
                current.append(c);
            } else if (c == ')') {
                parenDepth--;
                current.append(c);
            } else if (c == ',' && parenDepth == 0) {
                columnDefs.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }

        // Add the last column definition
        if (current.length() > 0) {
            columnDefs.add(current.toString().trim());
        }

        return columnDefs.toArray(new String[0]);
    }

    // FIXED: Enhanced column definition parsing
    private void parseColumnDefinition(Table table, String columnDef){
        System.out.println("DEBUG: Parsing column definition: '" + columnDef + "'");

        // Remove extra whitespace and normalize
        columnDef = columnDef.trim().replaceAll("\\s+", " ");

        // Split on whitespace
        String[] parts = columnDef.split("\\s+");
        if(parts.length < 2){
            System.out.println("ERROR: Invalid column definition: " + columnDef);
            return;
        }

        String columnName = parts[0].toLowerCase();
        String dataType = parts[1].toUpperCase();

        // Remove parentheses from data types like VARCHAR(50)
        if(dataType.contains("(")){
            dataType = dataType.substring(0, dataType.indexOf("("));
        }

        boolean isPrimary = false;
        boolean isNullable = true;

        // Check for PRIMARY KEY and NOT NULL - improved parsing
        String fullDef = columnDef.toUpperCase();

        // Check for PRIMARY KEY (can be "PRIMARY KEY" or separate "PRIMARY" and "KEY")
        if(fullDef.contains("PRIMARY KEY") ||
                (fullDef.contains("PRIMARY") && fullDef.contains("KEY"))){
            isPrimary = true;
            isNullable = false; // Primary keys are implicitly NOT NULL
        }

        // Check for NOT NULL
        if(fullDef.contains("NOT NULL")){
            isNullable = false;
        }

        // Map SQL types to Java types
        Class<?> javaType = String.class;
        switch(dataType){
            case "INT":
            case "INTEGER":
                javaType = Integer.class;
                break;
            case "DOUBLE":
            case "DECIMAL":
            case "FLOAT":
                javaType = Double.class;
                break;
            case "VARCHAR":
            case "TEXT":
            case "CHAR":
                javaType = String.class;
                break;
            default:
                System.out.println("WARNING: Unknown data type '" + dataType + "', defaulting to String");
                javaType = String.class;
        }

        System.out.println("DEBUG: Adding column - Name: " + columnName +
                ", Type: " + javaType.getSimpleName() +
                ", Primary: " + isPrimary +
                ", Nullable: " + isNullable);

        table.addColumn(columnName, javaType, isPrimary, isNullable);
    }
}