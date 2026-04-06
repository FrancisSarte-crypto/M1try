import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UserSystem userSystem = new UserSystem();
        SessionSystem sessionSystem = new SessionSystem();

        userSystem.createTable();
        sessionSystem.createSessionTable();

        while (true) {
            System.out.println("\n=== Welcome ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    boolean loggedIn = userSystem.userLogin(sc);
                    if (loggedIn) {
                        System.out.print("Enter your registered email: ");
                        String email = sc.nextLine().trim();
                        while (true) {
                            System.out.println("\n--- Athlete Menu ---");
                            System.out.println("1. View Training Sessions");
                            System.out.println("2. Book a Session");
                            System.out.println("3. View Profile");
                            System.out.println("4. Close");
                            System.out.print("Choose: ");

                            String loginChoice = sc.nextLine();
                            if (loginChoice.equals("1")) {
                                sessionSystem.viewTrainingSessions();
                            } else if (loginChoice.equals("2")) {
                                sessionSystem.bookTrainingSession(sc, email);
                            } else if (loginChoice.equals("3")) {
                                userSystem.viewUserProfile(email);
                            } else if (loginChoice.equals("4")) {
                                System.out.println("Logging out...");
                                break;
                            } else {
                                System.out.println("Invalid choice.");
                            }
                        }
                    }
                    break;
                case "2":
                    userSystem.userRegister(sc);
                    break;
                case "3":
                    System.out.println("Exiting...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}