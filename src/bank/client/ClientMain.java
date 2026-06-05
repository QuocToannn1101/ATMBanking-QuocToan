package bank.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args) {

        try (
            Socket socket = new Socket("localhost", 5000);
            Scanner sc = new Scanner(System.in);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()))
        ) {

            Thread listener = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println("SERVER: " + msg);
                    }
                } catch (Exception ignored) {}
            });

            listener.start();

            while (true) {
                String cmd = sc.nextLine();
                out.println(cmd);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}