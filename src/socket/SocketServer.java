package socket;

import database.DAO.UserDAO;
import database.DAO.CategoryDAO;
import database.DAO.TransactionDAO;
import database.DAO.BudgetDAO;
import model.User;
import model.Category;
import model.Transaction;
import model.Budget;

import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class SocketServer {
    private static final int PORT = 5000;
    private static ServerSocket serverSocket;
    private static boolean running = true;
    private static final Map<Integer, Socket> connectedUsers = new ConcurrentHashMap<>();
    private static final Map<Integer, PrintWriter> userWriters = new ConcurrentHashMap<>();

    private static final UserDAO userDAO = new UserDAO();
    private static final CategoryDAO categoryDAO = new CategoryDAO();
    private static final TransactionDAO transactionDAO = new TransactionDAO();
    private static final BudgetDAO budgetDAO = new BudgetDAO();

    public static void startServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Socket Server started on port " + PORT);
            System.out.println("Waiting for clients...");

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket.getRemoteSocketAddress());
                    new Thread(new ClientHandler(clientSocket)).start();
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    public static void stopServer() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
            for (Socket socket : connectedUsers.values()) {
                socket.close();
            }
            connectedUsers.clear();
            userWriters.clear();
            System.out.println("Server stopped");
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket clientSocket;
        private BufferedReader in;
        private PrintWriter out;
        private User currentUser;
        private int userId;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                out = new PrintWriter(clientSocket.getOutputStream(), true);

                String message;
                while ((message = in.readLine()) != null) {
                    String response = processMessage(message);
                    out.println(response);
                    if (!running) break;
                }
            } catch (IOException e) {
                System.err.println("Client handler error: " + e.getMessage());
            } finally {
                disconnect();
            }
        }

        private String processMessage(String message) {
            try {
                String[] parts = message.split("\\|");
                String command = parts[0];

                switch (command) {
                    case "LOGIN":
                        return handleLogin(parts);
                    case "LOGOUT":
                        return handleLogout();
                    case "GET_ALL_USERS":
                        return handleGetAllUsers(parts);
                    case "ADD_USER":
                        return handleAddUser(parts);
                    case "UPDATE_USER":
                        return handleUpdateUser(parts);
                    case "DELETE_USER":
                        return handleDeleteUser(parts);
                    case "GET_ALL_CATEGORIES":
                        return handleGetAllCategories();
                    case "ADD_CATEGORY":
                        return handleAddCategory(parts);
                    case "UPDATE_CATEGORY":
                        return handleUpdateCategory(parts);
                    case "DELETE_CATEGORY":
                        return handleDeleteCategory(parts);
                    case "GET_TRANSACTIONS":
                        return handleGetTransactions(parts);
                    case "ADD_TRANSACTION":
                        return handleAddTransaction(parts);
                    case "UPDATE_TRANSACTION":
                        return handleUpdateTransaction(parts);
                    case "DELETE_TRANSACTION":
                        return handleDeleteTransaction(parts);
                    case "GET_BUDGETS":
                        return handleGetBudgets(parts);
                    case "ADD_BUDGET":
                        return handleAddBudget(parts);
                    case "UPDATE_BUDGET":
                        return handleUpdateBudget(parts);
                    case "DELETE_BUDGET":
                        return handleDeleteBudget(parts);
                    case "GET_SUMMARY":
                        return handleGetSummary(parts);
                    default:
                        return "ERROR|Unknown command";
                }
            } catch (Exception e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleLogin(String[] parts) {
            if (parts.length < 3) return "ERROR|Invalid login format";
            try {
                User user = userDAO.authenticate(parts[1], parts[2]);
                if (user != null) {
                    currentUser = user;
                    userId = user.getId();
                    connectedUsers.put(userId, clientSocket);
                    userWriters.put(userId, out);
                    return "SUCCESS|LOGIN|" + user.getId() + "|" + user.getUsername() + "|" + user.getRole();
                }
                return "ERROR|Invalid credentials";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleLogout() {
            disconnect();
            return "SUCCESS|LOGOUT";
        }

        private void disconnect() {
            if (userId > 0) {
                connectedUsers.remove(userId);
                userWriters.remove(userId);
            }
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private String handleGetAllUsers(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            try {
                List<User> users = userDAO.getAllUsers();
                StringBuilder sb = new StringBuilder("SUCCESS|USERS");
                for (User user : users) {
                    sb.append("|").append(user.getId()).append(",").append(user.getUsername()).append(",").append(user.getRole());
                }
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleAddUser(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            if (parts.length < 4) return "ERROR|Invalid format";
            try {
                User user = new User(parts[1], parts[2], parts[3]);
                boolean added = userDAO.addUser(user);
                return added ? "SUCCESS|ADD_USER" : "ERROR|Username exists";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleUpdateUser(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            if (parts.length < 5) return "ERROR|Invalid format";
            try {
                User user = new User(Integer.parseInt(parts[1]), parts[2], parts[3], parts[4]);
                boolean updated = userDAO.updateUser(user);
                return updated ? "SUCCESS|UPDATE_USER" : "ERROR|Update failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleDeleteUser(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            if (parts.length < 2) return "ERROR|Invalid format";
            try {
                boolean deleted = userDAO.deleteUser(Integer.parseInt(parts[1]));
                return deleted ? "SUCCESS|DELETE_USER" : "ERROR|Delete failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleGetAllCategories() {
            try {
                List<Category> categories = categoryDAO.getAllCategories();
                StringBuilder sb = new StringBuilder("SUCCESS|CATEGORIES");
                for (Category category : categories) {
                    sb.append("|").append(category.getId()).append(",").append(category.getName())
                      .append(",").append(category.getDescription() != null ? category.getDescription() : "");
                }
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleAddCategory(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            if (parts.length < 3) return "ERROR|Invalid format";
            try {
                Category category = new Category(parts[1], parts[2], currentUser != null ? currentUser.getId() : null);
                boolean added = categoryDAO.addCategory(category);
                return added ? "SUCCESS|ADD_CATEGORY" : "ERROR|Add failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleUpdateCategory(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            if (parts.length < 4) return "ERROR|Invalid format";
            try {
                Category category = new Category(Integer.parseInt(parts[1]), parts[2], parts[3]);
                boolean updated = categoryDAO.updateCategory(category);
                return updated ? "SUCCESS|UPDATE_CATEGORY" : "ERROR|Update failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleDeleteCategory(String[] parts) {
            if (!isAdmin()) return "ERROR|Access denied";
            if (parts.length < 2) return "ERROR|Invalid format";
            try {
                boolean deleted = categoryDAO.deleteCategory(Integer.parseInt(parts[1]));
                return deleted ? "SUCCESS|DELETE_CATEGORY" : "ERROR|Delete failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleGetTransactions(String[] parts) {
            try {
                List<Transaction> transactions;
                if (isAdmin() && parts.length > 1 && parts[1].equals("ALL")) {
                    transactions = transactionDAO.getAllTransactions();
                } else {
                    transactions = transactionDAO.getTransactionsByUserId(userId);
                }
                StringBuilder sb = new StringBuilder("SUCCESS|TRANSACTIONS");
                for (Transaction t : transactions) {
                    sb.append("|").append(t.getId()).append(",").append(t.getUserId())
                      .append(",").append(t.getCategoryId() != null ? t.getCategoryId() : "")
                      .append(",").append(t.getType())
                      .append(",").append(t.getAmount())
                      .append(",").append(t.getDescription() != null ? t.getDescription() : "")
                      .append(",").append(t.getTransactionDate());
                }
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleAddTransaction(String[] parts) {
            if (parts.length < 6) return "ERROR|Invalid format: expected 6 parts, got " + parts.length;
            try {
                Integer catId = parseIntOrNull(parts[1]);
                System.out.println("[DEBUG] Adding transaction - categoryId from UI: " + catId);
                Transaction t = new Transaction(userId, catId, parts[2],
                    new java.math.BigDecimal(parts[3]), parts[4], java.sql.Date.valueOf(parts[5]));
                boolean added = transactionDAO.addTransaction(t);
                broadcastToAdmins("UPDATE|TRANSACTIONS");
                return added ? "SUCCESS|ADD_TRANSACTION" : "ERROR|Add failed";
            } catch (Exception e) {
                return "ERROR|" + e.getClass().getSimpleName() + ": " + e.getMessage();
            }
        }

        private String handleUpdateTransaction(String[] parts) {
            if (parts.length < 7) return "ERROR|Invalid format: expected 7 parts, got " + parts.length;
            try {
                Transaction t = new Transaction(userId, parseIntOrNull(parts[1]), parts[2],
                    new java.math.BigDecimal(parts[3]), parts[4], java.sql.Date.valueOf(parts[5]));
                t.setId(Integer.parseInt(parts[6]));
                boolean updated = transactionDAO.updateTransaction(t);
                broadcastToAdmins("UPDATE|TRANSACTIONS");
                return updated ? "SUCCESS|UPDATE_TRANSACTION" : "ERROR|Update failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleDeleteTransaction(String[] parts) {
            if (parts.length < 2) return "ERROR|Invalid format";
            try {
                boolean deleted = transactionDAO.deleteTransaction(Integer.parseInt(parts[1]), userId);
                broadcastToAdmins("UPDATE|TRANSACTIONS");
                return deleted ? "SUCCESS|DELETE_TRANSACTION" : "ERROR|Delete failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleGetBudgets(String[] parts) {
            try {
                List<Budget> budgets;
                if (isAdmin() && parts.length > 1 && parts[1].equals("ALL")) {
                    budgets = budgetDAO.getAllBudgets();
                } else if (parts.length > 1) {
                    budgets = budgetDAO.getBudgetsByMonth(userId, parts[1]);
                } else {
                    String currentMonth = new SimpleDateFormat("yyyy-MM").format(new Date());
                    budgets = budgetDAO.getBudgetsByMonth(userId, currentMonth);
                }
                StringBuilder sb = new StringBuilder("SUCCESS|BUDGETS");
                for (Budget b : budgets) {
                    sb.append("|").append(b.getId()).append(",").append(b.getUserId())
                      .append(",").append(b.getCategoryId() != null ? b.getCategoryId() : "")
                      .append(",").append(b.getAmount())
                      .append(",").append(b.getMonth());
                }
                return sb.toString();
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleAddBudget(String[] parts) {
            if (parts.length < 4) return "ERROR|Invalid format";
            try {
                Budget budget = new Budget(userId, parseIntOrNull(parts[1]),
                    new java.math.BigDecimal(parts[2]), parts[3]);
                boolean added = budgetDAO.addBudget(budget);
                return added ? "SUCCESS|ADD_BUDGET" : "ERROR|Add failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleUpdateBudget(String[] parts) {
            if (parts.length < 3) return "ERROR|Invalid format";
            try {
                Budget budget = new Budget();
                budget.setId(Integer.parseInt(parts[1]));
                budget.setUserId(userId);
                budget.setAmount(new java.math.BigDecimal(parts[2]));
                boolean updated = budgetDAO.updateBudget(budget);
                return updated ? "SUCCESS|UPDATE_BUDGET" : "ERROR|Update failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleDeleteBudget(String[] parts) {
            if (parts.length < 2) return "ERROR|Invalid format";
            try {
                boolean deleted = budgetDAO.deleteBudget(Integer.parseInt(parts[1]), userId);
                return deleted ? "SUCCESS|DELETE_BUDGET" : "ERROR|Delete failed";
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private String handleGetSummary(String[] parts) {
            try {
                String month = parts.length > 1 ? parts[1] : new SimpleDateFormat("yyyy-MM").format(new Date());
                var income = transactionDAO.getTotalByType(userId, "INCOME", month);
                var expense = transactionDAO.getTotalByType(userId, "EXPENSE", month);
                var balance = income.subtract(expense);
                return "SUCCESS|SUMMARY|" + income + "|" + expense + "|" + balance;
            } catch (SQLException e) {
                return "ERROR|" + e.getMessage();
            }
        }

        private boolean isAdmin() {
            return currentUser != null && currentUser.isAdmin();
        }

        private Integer parseIntOrNull(String s) {
            try {
                return s.isEmpty() ? null : Integer.parseInt(s);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        private void broadcastToAdmins(String message) {
            for (Map.Entry<Integer, PrintWriter> entry : userWriters.entrySet()) {
                try {
                    User admin = userDAO.getUserById(entry.getKey());
                    if (admin != null && admin.isAdmin()) {
                        entry.getValue().println(message);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static boolean isRunning() {
        return running;
    }

    public static int getPort() {
        return PORT;
    }

    public static int getConnectedUserCount() {
        return connectedUsers.size();
    }
}