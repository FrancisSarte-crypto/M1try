import java.sql.*;
import java.util.Scanner;
import java.util.UUID;

public class SessionSystem {

    static final String DB_URL = "jdbc:sqlite:C:/Users/franciskiersarte/Downloads/mitry.db";

    public void createSessionTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS sessions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "label TEXT NOT NULL," +
                    "date TEXT NOT NULL," +
                    "coach TEXT NOT NULL," +
                    "slots INTEGER NOT NULL," +
                    "description TEXT)";
            stmt.execute(sql);

            String resSql = "CREATE TABLE IF NOT EXISTS reservations (" +
                    "reservationID TEXT PRIMARY KEY," +
                    "sessionID INTEGER NOT NULL," +
                    "athleteEmail TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "FOREIGN KEY(sessionID) REFERENCES sessions(id))";
            stmt.execute(resSql);

        } catch (SQLException e) {
            System.out.println("Failed to create sessions/reservations table.");
            e.printStackTrace();
        }
    }

    public void viewTrainingSessions() {
        String sql = "SELECT * FROM sessions";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean hasSessions = false;

            while (rs.next()) {
                hasSessions = true;
                System.out.println("Training Title: " + rs.getString("label"));
                System.out.println("Date & Time: " + rs.getString("date"));
                System.out.println("Trainer: " + rs.getString("coach"));
                System.out.println("Location: " + rs.getString("description"));
                System.out.println("-----------------------------");
            }

            if (!hasSessions) {
                System.out.println("No scheduled training sessions.");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving training sessions from database.");
            e.printStackTrace();
        }
    }

    public void bookTrainingSession(Scanner sc, String athleteEmail) {
        viewTrainingSessions();

        System.out.print("Enter the ID of the session you want to book: ");
        int sessionID;
        try {
            sessionID = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid session ID.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL)) {

            String checkSql = "SELECT slots FROM sessions WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, sessionID);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                int availableSlots = rs.getInt("slots");
                if (availableSlots <= 0) {
                    System.out.println("Unable to reserve session. No slots available.");
                    return;
                }

                String updateSql = "UPDATE sessions SET slots = slots - 1 WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, sessionID);
                updateStmt.executeUpdate();

                String reservationID = UUID.randomUUID().toString();
                String insertSql = "INSERT INTO reservations(reservationID, sessionID, athleteEmail, status) VALUES(?,?,?,?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, reservationID);
                insertStmt.setInt(2, sessionID);
                insertStmt.setString(3, athleteEmail);
                insertStmt.setString(4, "Confirmed");
                insertStmt.executeUpdate();

                System.out.println("Reservation confirmed. Your reservation ID: " + reservationID);

            } else {
                System.out.println("Session not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error booking the session.");
            e.printStackTrace();
        }
    }
}