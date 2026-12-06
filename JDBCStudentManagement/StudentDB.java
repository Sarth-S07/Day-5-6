
import java.sql.*;
import java.util.Scanner;

public class StudentDB {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Display Table Metadata");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    searchStudent();
                    break;

                case 4:
                    updateStudent();
                    break;

                case 5:
                    deleteStudent();
                    break;

                case 6:
                     displayMetadata();
                    break;

                case 7:
                    System.out.println("Exiting Student Management System...");
                    sc.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);

        sc.close();
    }

    static void addStudent() {

        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine();

            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                System.out.println("Invalid email!");
                return;
            }

            System.out.print("Enter Age: ");
            int age = sc.nextInt();

            if (age <= 0) {
                System.out.println("Age must be greater than 0!");
                return;
            }

            sc.nextLine();

            System.out.print("Enter Course: ");
            String course = sc.nextLine();

            System.out.print("Enter Marks: ");
            double marks = sc.nextDouble();

            String sql = "INSERT INTO students(name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setInt(3, age);
                ps.setString(4, course);
                ps.setDouble(5, marks);

                ps.executeUpdate();

                System.out.println("Student added successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    static void viewStudents() {

        String sql = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nID\tName\tEmail\tAge\tCourse\tMarks");

            while (rs.next()) {

                System.out.println(
                    rs.getInt("id") + "\t" +
                    rs.getString("name") + "\t" +
                    rs.getString("email") + "\t" +
                    rs.getInt("age") + "\t" +
                    rs.getString("course") + "\t" +
                    rs.getDouble("marks")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
 
    static void searchStudent() {

        try (Connection con = DBConnection.getConnection()) {

            sc.nextLine();

            System.out.println("\n1. Search by ID");
            System.out.println("2. Search by Name");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            String sql;

            if (choice == 1) {
                sql = "SELECT * FROM students WHERE id = ?";
            } else if (choice == 2) {
                sql = "SELECT * FROM students WHERE name LIKE ?";
            } else {
                System.out.println("Invalid choice!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                if (choice == 1) {
                    System.out.print("Enter Student ID: ");
                    ps.setInt(1, sc.nextInt());
                } else {
                    System.out.print("Enter Student Name: ");
                    ps.setString(1, "%" + sc.nextLine() + "%");
                }

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.isBeforeFirst()) {
                        System.out.println("No student found!");
                    }

                    while (rs.next()) {
                        System.out.println("ID: " + rs.getInt("id"));
                        System.out.println("Name: " + rs.getString("name"));
                        System.out.println("Email: " + rs.getString("email"));
                        System.out.println("Age: " + rs.getInt("age"));
                        System.out.println("Course: " + rs.getString("course"));
                        System.out.println("Marks: " + rs.getDouble("marks"));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
 

    static void updateStudent() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Student ID to update: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter New Name: ");
            String name = sc.nextLine();

            System.out.print("Enter New Email: ");
            String email = sc.nextLine();

            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                System.out.println("Invalid email!");
                return;
            }

            System.out.print("Enter New Age: ");
            int age = sc.nextInt();

            if (age <= 0) {
                System.out.println("Age must be greater than 0!");
                return;
            }

            sc.nextLine();

            System.out.print("Enter New Course: ");
            String course = sc.nextLine();

            System.out.print("Enter New Marks: ");
            double marks = sc.nextDouble();

            String sql = "UPDATE students SET name=?, email=?, age=?, course=?, marks=? WHERE id=?";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setInt(3, age);
                ps.setString(4, course);
                ps.setDouble(5, marks);
                ps.setInt(6, id);

                int rows = ps.executeUpdate();

                if (rows > 0)
                    System.out.println("Student updated successfully!");
                else
                    System.out.println("Student ID not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


static void deleteStudent() {

    try (Connection con = DBConnection.getConnection()) {

        System.out.print("Enter Student ID to delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM students WHERE id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Student deleted successfully!");
            else
                System.out.println("Student ID not found!");
        }

    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
}


static void displayMetadata() {

    String sql = "SELECT * FROM students";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        ResultSetMetaData meta = rs.getMetaData();

        int count = meta.getColumnCount();

        System.out.println("\n===== TABLE METADATA =====");

        System.out.println("Total Columns: " + count);

        for (int i = 1; i <= count; i++) {

            System.out.println(
                "Column Name: " + meta.getColumnName(i) +
                " | Data Type: " + meta.getColumnTypeName(i)
            );
        }

    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

}
