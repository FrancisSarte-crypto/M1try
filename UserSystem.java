import java.sql.*;
import java.util.Scanner;

public class UserSystem {

    static final String DB_URL = "jdbc:sqlite:C:/Users/franciskiersarte/Downloads/mitry.db";

    public void createTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "email TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "role TEXT NOT NULL," +
                    "sport_type TEXT)";
            stmt.execute(sql);

        } catch (SQLException e) {
            System.out.println("Database connection failed while creating table.");
            e.printStackTrace();
        }
    }

    public void userRegister(Scanner sc) {
        System.out.println("\nWelcome to the sports training academy");

        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("Email cannot be empty.");
            return;
        }

        System.out.print("Full Name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Full Name cannot be empty.");
            return;
        }

        System.out.print("Sport: ");
        String sportType = sc.nextLine().trim();
        if (sportType.isEmpty()) {
            System.out.println("Sport cannot be empty.");
            return;
        }

        String role = "";
        while (true) {
            System.out.println("Select Role:");
            System.out.println("1. Athlete");
            System.out.println("2. Trainer");
            System.out.print("Choose: ");
            String input = sc.nextLine();

            if (input.equals("1")) {
                role = "athlete";
                break;
            } else if (input.equals("2")) {
                role = "trainer";
                break;
            } else {
                System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        }

        System.out.print("Password: ");
        String password = sc.nextLine();
        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return;
        }

        System.out.print("Confirm Password: ");
        String confirmPassword = sc.nextLine();
        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String checkSql = "SELECT id FROM users WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                System.out.println("Email already exists. Please use a different email.");
                return;
            }

            String sql = "INSERT INTO users(name, email, password, role, sport_type) VALUES(?,?,?,?,?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, password);
            pstmt.setString(4, role);
            pstmt.setString(5, sportType);
            pstmt.executeUpdate();

            System.out.println("Account created successfully.");

        } catch (SQLException e) {
            System.out.println("Database error occurred during registration.");
            e.printStackTrace();
        }
    }

    public boolean userLogin(Scanner sc) {
        System.out.print("Enter email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "SELECT role, sport_type, name FROM users WHERE email = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("\nLogin successful. Redirecting to dashboard...");
                return true;
            } else {
                System.out.println("Invalid email or password.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Database connection failed during login.");
            e.printStackTrace();
            return false;
        }
    }

    public void viewUserProfile(String email) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "SELECT name, email, role, sport_type FROM users WHERE email = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("\n--- User Profile ---");
                System.out.println("Full Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Role: " + rs.getString("role"));
                System.out.println("Sport Type: " + rs.getString("sport_type"));
                System.out.println("-------------------");
            } else {
                System.out.println("Profile not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving profile from database.");
            e.printStackTrace();
        }
    }
}