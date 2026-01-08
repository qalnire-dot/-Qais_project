import java.net.Socket;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Scanner;

public class QAClient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            String[] data = readInput(sc);

            Socket socket = new Socket("localhost", 3306);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            sendData(out, data);
            receiveResponse(in);

            socket.close();

        } catch (Exception e) {
            System.out.println("Error connecting to server.");
        }

        sc.close();
    }

    private static String[] readInput(Scanner sc) {

        System.out.print("Enter Patient ID: ");
        String id = sc.next();

        System.out.print("Enter Visit Date (yyyy-mm-dd): ");
        String date = sc.next();

        System.out.print("Enter Patient Type (Outpatient/Inpatient/Emergency): ");
        String type = sc.next();

        System.out.print("Enter Service Code: ");
        String service = sc.next();

        return new String[]{id, date, type, service};
    }

    private static void sendData(DataOutputStream out, String[] data) throws Exception {
        out.writeInt(Integer.parseInt(data[0]));
        out.writeUTF(data[1]);
        out.writeUTF(data[2]);
        out.writeUTF(data[3]);
        out.flush();
    }

    private static void receiveResponse(DataInputStream in) throws Exception {

        String message;
        String name = in.readUTF();

        if ("NOT_FOUND".equals(name)) {
            message = "Patient not found.";
        } else {
            String plan = in.readUTF();
            double base = in.readDouble();
            double total = in.readDouble();

            message = buildBill(name, plan, base, total);
        }

        System.out.println(message);
    }

    private static String buildBill(String name, String plan, double base, double total) {

        StringBuilder sb = new StringBuilder();
        sb.append("\n--- BILL DETAILS ---\n");
        sb.append("Patient Name: ").append(name).append("\n");
        sb.append("Insurance Plan: ").append(plan).append("\n");
        sb.append("Service Cost: ").append(base).append("\n");
        sb.append("Final Bill Amount: ").append(total);

        return sb.toString();
    }
}
