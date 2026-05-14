import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 12345);
             Scanner scanner = new Scanner(System.in)) {

            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            System.out.println(in.readUTF());

            while (true) {
                System.out.print("Ваш хід (рядок 0-2, стовпець 0-2. Вкажіть хід через пробіл): ");
                int row = scanner.nextInt();
                int col = scanner.nextInt();

                out.writeInt(row);
                out.writeInt(col);

                String serverResponse = in.readUTF();
                System.out.println(serverResponse);

                String board = in.readUTF();
                System.out.println(board);

            }
        } catch (Exception e) {
            System.err.println("Зв'язок розірвано: " + e.getMessage());
        }
    }
}
