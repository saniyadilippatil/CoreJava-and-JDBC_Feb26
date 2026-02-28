package Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class AttendanceManagementSystem {

    static final String URL = "jdbc:mysql://localhost:3306/college1";
    static final String USER = "root"; // replace with your DB username
    static final String PASS = "root"; // replace with your DB password

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {

            while (true) {
                System.out.println("\n--- College Attendance Management System ---");
                System.out.println("1. Add Student");
                System.out.println("2. Mark Attendance");
                System.out.println("3. View Attendance");
                System.out.println("4. Update Student");
                System.out.println("5. Delete Student");
                System.out.println("6. Exit");
                System.out.print("Choose option: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        System.out.print("Enter Student Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Course: ");
                        String course = sc.nextLine();
                        addStudent(con, name, course);
                        break;
                    case 2:
                        markAttendance(con, sc);
                        break;
                    case 3:
                        viewAttendance(con);
                        break;
                    case 4:
                        updateStudent(con, sc);
                        break;
                    case 5:
                        deleteStudent(con, sc);
                        break;
                    case 6:
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void addStudent(Connection con, String name, String course) throws SQLException {
        String sql = "INSERT INTO students(name, course) VALUES(?, ?)";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, course);
            int rows = pst.executeUpdate();
            System.out.println(rows + " student added successfully.");
        }
    }

    public static void markAttendance(Connection con, Scanner sc) throws SQLException {
        viewStudents(con);
        System.out.print("Enter Student ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        // Check if student exists
        PreparedStatement checkStudent = con.prepareStatement("SELECT id FROM students WHERE id=?");
        checkStudent.setInt(1, id);
        ResultSet rs = checkStudent.executeQuery();
        if (!rs.next()) {
            System.out.println("Error: Student ID does not exist!");
            return;
        }

        System.out.print("Enter Date (YYYY-MM-DD): ");
        String dateInput = sc.nextLine();
        LocalDate date;
        try {
            date = LocalDate.parse(dateInput); // validate date format
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format! Use YYYY-MM-DD.");
            return;
        }

        System.out.print("Enter Status (Present/Absent): ");
        String status = sc.nextLine();
        if (!status.equalsIgnoreCase("Present") && !status.equalsIgnoreCase("Absent")) {
            System.out.println("Invalid status! Use 'Present' or 'Absent'.");
            return;
        }

        String sql = "INSERT INTO attendance(student_id, date, status) VALUES(?, ?, ?)";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.setDate(2, Date.valueOf(date));
            pst.setString(3, status);
            pst.executeUpdate();
            System.out.println("Attendance marked successfully.");
        } catch (SQLException e) {
            System.out.println("Error inserting attendance: " + e.getMessage());
        }
    }

    public static void viewAttendance(Connection con) throws SQLException {
        String sql = "SELECT a.attendance_id, s.name, s.course, a.date, a.status " +
                     "FROM attendance a JOIN students s ON a.student_id = s.id " +
                     "ORDER BY a.date";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nAttendance Records:");
            System.out.println("ID | Name | Course | Date | Status");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %s | %s%n",
                        rs.getInt("attendance_id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getDate("date"),
                        rs.getString("status"));
            }
        }
    }

    public static void updateStudent(Connection con, Scanner sc) throws SQLException {
        viewStudents(con);
        System.out.print("Enter Student ID to Update: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter New Name: ");
        String name = sc.nextLine();
        System.out.print("Enter New Course: ");
        String course = sc.nextLine();

        String sql = "UPDATE students SET name=?, course=? WHERE id=?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, course);
            pst.setInt(3, id);
            int rows = pst.executeUpdate();
            System.out.println(rows + " student updated successfully.");
        }
    }

    public static void deleteStudent(Connection con, Scanner sc) throws SQLException {
        viewStudents(con);
        System.out.print("Enter Student ID to Delete: ");
        int id = sc.nextInt();

        // Optional: delete attendance first to avoid FK error
        try (PreparedStatement pst = con.prepareStatement("DELETE FROM attendance WHERE student_id=?")) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }

        String sql = "DELETE FROM students WHERE id=?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            System.out.println(rows + " student deleted successfully.");
        }
    }

    public static void viewStudents(Connection con) throws SQLException {
        String sql = "SELECT * FROM students";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nStudent List:");
            System.out.println("ID | Name | Course");
            while (rs.next()) {
                System.out.printf("%d | %s | %s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"));
            }
        }
    }
}