package controller;

import model.Transaction;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class TransactionController {

    public static List<Transaction> getTransactions(boolean allUsers) {
        String command = allUsers ? "GET_TRANSACTIONS|ALL" : "GET_TRANSACTIONS";
        String response = AuthController.sendCommand(command);
        if (response != null && response.startsWith("SUCCESS|TRANSACTIONS")) {
            return parseTransactions(response);
        }
        return new ArrayList<>();
    }

    public static List<Transaction> getUserTransactions() {
        return getTransactions(false);
    }

    public static List<Transaction> getAllTransactions() {
        return getTransactions(true);
    }

    public static boolean addTransaction(Integer categoryId, String type, BigDecimal amount, String description, Date date) {
        String catId = categoryId != null ? String.valueOf(categoryId) : "";
        String command = "ADD_TRANSACTION|" + catId + "|" + type + "|" + amount + "|" + description + "|" + date;
        System.out.println("[CLIENT] Sending: " + command);
        String response = AuthController.sendCommand(command);
        System.out.println("[CLIENT] Response: " + response);
        return response != null && response.startsWith("SUCCESS|ADD_TRANSACTION");
    }

    public static boolean updateTransaction(int id, Integer categoryId, String type, BigDecimal amount, String description, Date date) {
        String catId = categoryId != null ? String.valueOf(categoryId) : "";
        String response = AuthController.sendCommand("UPDATE_TRANSACTION|" + catId + "|" + type + "|" + amount + "|" + description + "|" + date + "|" + id);
        return response != null && response.startsWith("SUCCESS|UPDATE_TRANSACTION");
    }

    public static boolean deleteTransaction(int id) {
        String response = AuthController.sendCommand("DELETE_TRANSACTION|" + id);
        return response != null && response.startsWith("SUCCESS|DELETE_TRANSACTION");
    }

    public static String[] getSummary(String month) {
        String command = month != null ? "GET_SUMMARY|" + month : "GET_SUMMARY";
        String response = AuthController.sendCommand(command);
        if (response != null && response.startsWith("SUCCESS|SUMMARY|")) {
            String[] parts = response.split("\\|");
            if (parts.length >= 4) {
                return new String[]{parts[1], parts[2], parts[3]};
            }
        }
        return new String[]{"0", "0", "0"};
    }

    private static List<Transaction> parseTransactions(String response) {
        List<Transaction> transactions = new ArrayList<>();
        String[] parts = response.split("\\|");
        for (int i = 2; i < parts.length; i++) {
            String[] transParts = parts[i].split(",");
            if (transParts.length >= 6) {
                Transaction t = new Transaction();
                t.setId(Integer.parseInt(transParts[0]));
                t.setUserId(Integer.parseInt(transParts[1]));
                if (!transParts[2].isEmpty()) {
                    t.setCategoryId(Integer.parseInt(transParts[2]));
                }
                t.setType(transParts[3]);
                t.setAmount(new BigDecimal(transParts[4]));
                if (transParts.length > 5 && !transParts[5].isEmpty()) {
                    t.setDescription(transParts[5]);
                }
                if (transParts.length > 6) {
                    t.setTransactionDate(Date.valueOf(transParts[6]));
                }
                transactions.add(t);
            }
        }
        return transactions;
    }
}
