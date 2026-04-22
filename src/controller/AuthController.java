package controller;

import database.DAO.UserDAO;
import model.User;
import socket.SocketClient;

import java.sql.SQLException;
import java.util.List;

public class AuthController {
    private static UserDAO userDAO = new UserDAO();
    private static SocketClient socketClient;
    private static User currentUser;

    public static boolean connectToServer(String host, int port) {
        socketClient = new SocketClient(host, port);
        return socketClient.connect();
    }

    public static boolean login(String username, String password) {
        if (socketClient == null || !socketClient.isConnected()) {
            socketClient = new SocketClient("localhost", 5000);
            if (!socketClient.connect()) {
                return false;
            }
        }

        String response = socketClient.sendMessage("LOGIN|" + username + "|" + password);
        if (response != null && response.startsWith("SUCCESS|LOGIN|")) {
            String[] parts = response.split("\\|");
            currentUser = new User();
            currentUser.setId(Integer.parseInt(parts[2]));
            currentUser.setUsername(parts[3]);
            currentUser.setRole(parts[4]);
            return true;
        }
        return false;
    }

    public static void logout() {
        if (socketClient != null) {
            socketClient.sendMessage("LOGOUT");
            socketClient.disconnect();
            socketClient = null;
        }
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public static SocketClient getSocketClient() {
        return socketClient;
    }

    public static String sendCommand(String command) {
        System.out.println("[AUTH CONTROLLER] sendCommand called with: " + command);
        if (socketClient != null && socketClient.isConnected()) {
            String response = socketClient.sendMessage(command);
            System.out.println("[AUTH CONTROLLER] Response: " + response);
            return response;
        }
        return "ERROR|Not connected to server";
    }

    public static List<User> getAllUsers() {
        String response = sendCommand("GET_ALL_USERS");
        if (response != null && response.startsWith("SUCCESS|USERS")) {
            return parseUsers(response);
        }
        return null;
    }

    public static boolean addUser(String username, String password, String role) {
        String response = sendCommand("ADD_USER|" + username + "|" + password + "|" + role);
        return response != null && response.startsWith("SUCCESS|ADD_USER");
    }

    public static boolean updateUser(int id, String username, String password, String role) {
        String response = sendCommand("UPDATE_USER|" + id + "|" + username + "|" + password + "|" + role);
        return response != null && response.startsWith("SUCCESS|UPDATE_USER");
    }

    public static boolean deleteUser(int id) {
        String response = sendCommand("DELETE_USER|" + id);
        return response != null && response.startsWith("SUCCESS|DELETE_USER");
    }

    private static java.util.List<User> parseUsers(String response) {
        java.util.List<User> users = new java.util.ArrayList<>();
        String[] parts = response.split("\\|");
        for (int i = 2; i < parts.length; i++) {
            String[] userParts = parts[i].split(",");
            if (userParts.length >= 3) {
                User user = new User();
                user.setId(Integer.parseInt(userParts[0]));
                user.setUsername(userParts[1]);
                user.setRole(userParts[2]);
                users.add(user);
            }
        }
        return users;
    }

    public static boolean isConnected() {
        return socketClient != null && socketClient.isConnected();
    }
}
