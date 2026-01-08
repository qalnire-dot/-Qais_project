import java.util.ArrayList;
import java.util.Scanner;

public class Utility {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ArrayList<String> services = new ArrayList<>();
        int choice = -1;

        while (choice != 4) {

            showMenu();
            choice = readChoice(sc);

            String message = "";

            switch (choice) {

                case 1:
                    message = addService(sc, services);
                    break;

                case 2:
                    message = listServices(services);
                    break;

                case 3:
                    message = removeService(sc, services);
                    break;

                case 4:
                    message = "Goodbye!";
                    break;

                default:
                    message = "Invalid choice.";
            }

            System.out.println(message);
        }

        sc.close();
    }

    private static void showMenu() {
        System.out.println("\n=== Service Management System ===");
        System.out.println("1. Add Service");
        System.out.println("2. View Services");
        System.out.println("3. Remove Service");
        System.out.println("4. Closing");
        System.out.print("Enter choice: ");
    }

    private static int readChoice(Scanner sc) {
        if (sc.hasNextInt()) {
            return sc.nextInt();
        }
        sc.next();
        return -1;
    }

    private static String addService(Scanner sc, ArrayList<String> services) {
        System.out.print("Enter Service Code: ");
        services.add(sc.next().toUpperCase());
        return "Service added.";
    }

    private static String listServices(ArrayList<String> services) {

        if (services.isEmpty()) {
            return "No services available.";
        }

        StringBuilder sb = new StringBuilder("--- Available Services ---\n");
        int index = 1;

        for (String s : services) {
            sb.append(index++).append(". ").append(s).append("\n");
        }

        return sb.toString();
    }

    private static String removeService(Scanner sc, ArrayList<String> services) {
        System.out.print("Enter Service Code to remove: ");
        return services.remove(sc.next().toUpperCase())
                ? "Service removed."
                : "Service not found.";
    }
}
