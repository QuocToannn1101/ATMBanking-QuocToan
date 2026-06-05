package bank.server;

import bank.model.Account;
import java.util.HashMap;
import java.util.Map;

public class BankServer {

    private final Map<String, Account> accounts = new HashMap<>();
    private final Map<String, ClientHandler> onlineClients = new HashMap<>();

    public BankServer() {
        accounts.put("a", new Account("a", "123", 1000));
        accounts.put("b", new Account("b", "123", 500));
    }

    public synchronized boolean login(String user, String pass, ClientHandler client) {
        Account acc = accounts.get(user);
        if (acc != null && acc.checkPassword(pass)) {
            onlineClients.put(user, client);
            return true;
        }
        return false;
    }

    public synchronized String withdraw(String user, double amount) {
        Account acc = accounts.get(user);
        if (acc == null) return "Account not found";

        if (acc.withdraw(amount)) {
            return "Withdraw OK. Balance: " + acc.getBalance();
        }
        return "Not enough balance";
    }

    public synchronized String transfer(String from, String to, double amount) {
        Account a = accounts.get(from);
        Account b = accounts.get(to);

        if (a == null || b == null) return "Account not found";

        if (a.transferTo(b, amount)) {

            ClientHandler receiver = onlineClients.get(to);
            if (receiver != null) {
                receiver.sendMessage(
                        "You received " + amount + " from " + from +
                        ". Balance: " + b.getBalance()
                );
            }

            return "Transfer OK. Your balance: " + a.getBalance();
        }

        return "Not enough balance";
    }
}