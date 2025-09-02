public class Main {
    public static void main(String[] args) {
        System.out.println("=== Volatile Database System Demo ===\n");

        // Initialize database
        DataBase db = new DataBase();
        Query queryProcessor = new Query(db);

        try {
            // Demo 1: Create Tables
            System.out.println("1. Creating Tables:");
            System.out.println("-------------------");

            queryProcessor.execute("CREATE TABLE students (id INT PRIMARY KEY, name VARCHAR(50) NOT NULL, age INT, gpa DOUBLE)");
            queryProcessor.execute("CREATE TABLE courses (course_id INT PRIMARY KEY, course_name VARCHAR(100) NOT NULL, credits INT)");

            System.out.println();

            // Demo 2: Describe Tables
            System.out.println("2. Describing Tables:");
            System.out.println("---------------------");

            queryProcessor.execute("DESCRIBE students");
            System.out.println();
            queryProcessor.execute("DESC courses");
            System.out.println();

            // Demo 3: Create Additional Indexes
            System.out.println("3. Creating Secondary Indexes:");
            System.out.println("------------------------------");

            queryProcessor.execute("CREATE INDEX ON students (name)");
            queryProcessor.execute("CREATE INDEX ON students (gpa)");
            queryProcessor.execute("CREATE INDEX ON courses (credits)");

            System.out.println();

            // Demo 4: Insert Data
            System.out.println("4. Inserting Data:");
            System.out.println("------------------");

            // Insert students
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (1, 'Alice Johnson', 20, 3.8)");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (2, 'Bob Smith', 22, 3.2)");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (3, 'Charlie Brown', 19, 3.9)");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (4, 'Diana Prince', 21, 3.6)");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (5, 'Eva Martinez', 20, 3.4)");

            // Insert courses
            queryProcessor.execute("INSERT INTO courses (course_id, course_name, credits) VALUES (101, 'Database Systems', 4)");
            queryProcessor.execute("INSERT INTO courses (course_id, course_name, credits) VALUES (102, 'Data Structures', 3)");
            queryProcessor.execute("INSERT INTO courses (course_id, course_name, credits) VALUES (103, 'Web Development', 3)");
            queryProcessor.execute("INSERT INTO courses (course_id, course_name, credits) VALUES (104, 'Machine Learning', 4)");

            System.out.println();

            // Demo 5: Basic SELECT Queries
            System.out.println("5. Basic SELECT Queries:");
            System.out.println("------------------------");

            System.out.println("All students:");
            queryProcessor.execute("SELECT * FROM students");
            System.out.println();

            System.out.println("All courses:");
            queryProcessor.execute("SELECT * FROM courses");
            System.out.println();

            System.out.println("Select specific columns:");
            queryProcessor.execute("SELECT name, gpa FROM students");
            System.out.println();

            // Demo 6: WHERE Clause Queries
            System.out.println("6. WHERE Clause Queries:");
            System.out.println("-------------------------");

            System.out.println("Students with GPA > 3.5:");
            queryProcessor.execute("SELECT * FROM students WHERE gpa > 3.5");
            System.out.println();

            System.out.println("Students aged 20:");
            queryProcessor.execute("SELECT name, age FROM students WHERE age = 20");
            System.out.println();

            System.out.println("Courses with 4 credits:");
            queryProcessor.execute("SELECT * FROM courses WHERE credits = 4");
            System.out.println();

            System.out.println("Students with GPA >= 3.6:");
            queryProcessor.execute("SELECT name, gpa FROM students WHERE gpa >= 3.6");
            System.out.println();

            // Demo 7: UPDATE Operations
            System.out.println("7. UPDATE Operations:");
            System.out.println("---------------------");

            System.out.println("Updating Bob's GPA:");
            queryProcessor.execute("UPDATE students SET gpa = 3.5 WHERE name = 'Bob Smith'");
            queryProcessor.execute("SELECT * FROM students WHERE name = 'Bob Smith'");
            System.out.println();

            System.out.println("Updating all 3-credit courses to 4 credits:");
            queryProcessor.execute("UPDATE courses SET credits = 4 WHERE credits = 3");
            queryProcessor.execute("SELECT * FROM courses");
            System.out.println();

            // Demo 8: Error Handling Tests
            System.out.println("8. Error Handling Tests:");
            System.out.println("------------------------");

            System.out.println("Attempting to insert duplicate primary key:");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (1, 'John Doe', 23, 3.0)");
            System.out.println();

            System.out.println("Attempting to insert null in NOT NULL column:");
            queryProcessor.execute("INSERT INTO students (id, age, gpa) VALUES (6, 22, 3.1)");
            System.out.println();

            System.out.println("Attempting to query non-existent table:");
            queryProcessor.execute("SELECT * FROM professors");
            System.out.println();

            System.out.println("Attempting to create duplicate index:");
            queryProcessor.execute("CREATE INDEX ON students (name)");
            System.out.println();

            // Demo 9: DELETE Operations
            System.out.println("9. DELETE Operations:");
            System.out.println("---------------------");

            System.out.println("Before deletion - All students:");
            queryProcessor.execute("SELECT * FROM students");
            System.out.println();

            System.out.println("Deleting students with age < 21:");
            queryProcessor.execute("DELETE FROM students WHERE age < 21");
            System.out.println();

            System.out.println("After deletion:");
            queryProcessor.execute("SELECT * FROM students");
            System.out.println();

            // Demo 10: Index Management
            System.out.println("10. Index Management:");
            System.out.println("---------------------");

            System.out.println("Current indexes on students table:");
            queryProcessor.execute("DESCRIBE students");
            System.out.println();

            System.out.println("Dropping index on gpa:");
            queryProcessor.execute("DROP INDEX gpa ON students");
            System.out.println();

            System.out.println("Indexes after dropping gpa index:");
            queryProcessor.execute("DESCRIBE students");
            System.out.println();

            // Demo 11: Advanced Scenarios
            System.out.println("11. Advanced Scenarios:");
            System.out.println("-----------------------");

            // Insert more data for range testing
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (6, 'Frank Wilson', 19, 2.8)");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (7, 'Grace Lee', 23, 3.7)");
            queryProcessor.execute("INSERT INTO students (id, name, age, gpa) VALUES (8, 'Henry Kim', 24, 3.3)");

            System.out.println("All students after adding more data:");
            queryProcessor.execute("SELECT * FROM students");
            System.out.println();

            System.out.println("Students with GPA between 3.0 and 3.5:");
            queryProcessor.execute("SELECT name, gpa FROM students WHERE gpa >= 3.0");
            queryProcessor.execute("SELECT name, gpa FROM students WHERE gpa <= 3.5");
            System.out.println();

            // Demo 12: Safe State Testing
            System.out.println("12. Safe State Testing:");
            System.out.println("-----------------------");

            System.out.println("Current safe state: " + db.getSafeState());
            System.out.println("Attempting to delete table with safe state ON:");
            System.out.println(db.deleteTable("courses"));
            System.out.println();

            System.out.println("Turning off safe state:");
            db.setSafeState(false);
            System.out.println("Attempting to delete table with safe state OFF:");
            System.out.println(db.deleteTable("courses"));
            System.out.println();

            System.out.println("Remaining tables: " + java.util.Arrays.toString(db.getTableNames()));

        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n=== Database Demo Complete ===");
    }

    // Helper method to demonstrate database state
    private static void showDatabaseState(DataBase db) {
        System.out.println("Database State:");
        System.out.println("Tables: " + java.util.Arrays.toString(db.getTableNames()));
        System.out.println("Safe State: " + db.getSafeState());
        System.out.println("Table Count: " + db.getTableCount());
        System.out.println();
    }
}