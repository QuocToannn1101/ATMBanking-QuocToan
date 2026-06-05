package bank.server;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {

    private final Socket socket;
    private final BankServer bank;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket, BankServer bank) {
        this.socket = socket;
        this.bank = bank;
    }

    public void sendMessage(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }

    @Override
    public void run() {

        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()))
        ) {
            out = new PrintWriter(socket.getOutputStream(), true);

            String line;

            while ((line = in.readLine()) != null) {

                String[] parts = line.split(" ");
                String cmd = parts[0];

                switch (cmd) {

                    case "login":
                        username = parts[1];
                        String pass = parts[2];

                        if (bank.login(username, pass, this)) {
                            out.println("Login OK");
                        } else {
                            out.println("Login FAIL");
                        }
                        break;

                    case "withdraw":
                        double w = Double.parseDouble(parts[1]);
                        out.println(bank.withdraw(username, w));
                        break;

                    case "transfer":
                        String to = parts[1];
                        double t = Double.parseDouble(parts[2]);
                        out.println(bank.transfer(username, to, t));
                        break;
                }
            }

        } catch (Exception e) {
            System.out.println("Client disconnected");
        }
    }
}