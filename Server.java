import java.io.*;
import java.net.*;
import java.sql.*;

public class Server {

    public static void main(String[] args) {

        System.out.println("Server Started...");

        try (ServerSocket serverSocket = new ServerSocket(3306)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected");
                processClient(socket);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void processClient(Socket socket) {

        try (
                DataInputStream input = new DataInputStream(socket.getInputStream());
                DataOutputStream output = new DataOutputStream(socket.getOutputStream())
        ) {

            int patientId = input.readInt();
            String visitDate = input.readUTF();
            String patientType = input.readUTF();
            String serviceCode = input.readUTF();

            Connection con = DriverManager.getConnection(
                    "jdbc:derby://localhost:1527/QAIS", "qais", "qais1234"
            );

            PreparedStatement ps = con.prepareStatement(
                    "SELECT QA_PATIENR_NAME, QA_PLAN FROM QAPAT WHERE QA_ID = ?"
            );
            ps.setInt(1, patientId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                output.writeUTF("NOT_FOUND");
                return;
            }

            String name = rs.getString(1);
            String plan = rs.getString(2);

            double basePrice = getServicePrice(serviceCode);
            double finalBill = calculateBill(basePrice, plan, patientType);

            PreparedStatement ps2 = con.prepareStatement(
                    "INSERT INTO QABILLS(QA_ID, VISIT_DATE, BILLS) VALUES (?, ?, ?)"
            );
            ps2.setInt(1, patientId);
            ps2.setDate(2, Date.valueOf(visitDate));
            ps2.setDouble(3, finalBill);
            ps2.executeUpdate();

            output.writeUTF(name);
            output.writeUTF(plan);
            output.writeDouble(basePrice);
            output.writeDouble(finalBill);

            rs.close();
            ps.close();
            ps2.close();
            con.close();
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double getServicePrice(String code) {
        switch (code) {
            case "CONS100": return 12;
            case "LAB210": return 8.5;
            case "IMG330": return 25;
            case "US400": return 35;
            case "MRI700": return 180;
            default: return 0;
        }
    }

    private static double calculateBill(double price, String plan, String type) {

        double discount = plan.equalsIgnoreCase("Premium") ? 0.15 :
                          plan.equalsIgnoreCase("Standard") ? 0.10 : 0;

        double surcharge = type.equalsIgnoreCase("Inpatient") ? 0.05 :
                           type.equalsIgnoreCase("Emergency") ? 0.15 : 0;

        return price - (price * discount) + (price * surcharge);
    }
}
