package bank.server;

import java.net.ServerSocket;
import java.net.Socket;

public class ServerMain {

    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(5000)) {

            BankServer bank = new BankServer();
            System.out.println("Server started...");

            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, bank);
                handler.start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}