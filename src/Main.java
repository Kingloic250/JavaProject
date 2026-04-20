import database.DBConnection;
import socket.SocketServer;
import view.LoginFrame;

import javax.swing.*;

public class Main {
    private static Thread socketServerThread;

    public static void main(String[] args) {
        System.out.println("=== Smart Personal Budget Tracker ===");
        System.out.println("Starting application...");

        if (!testDatabaseConnection()) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to database.\nPlease run database_setup.sql first!",
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        startSocketServer();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down...");
            SocketServer.stopServer();
            DBConnection.closeConnection();
        }));
    }

    private static boolean testDatabaseConnection() {
        System.out.println("Testing database connection...");
        try {
            if (DBConnection.testConnection()) {
                System.out.println("Database connected successfully!");
                return true;
            }
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
        return false;
    }

    private static void startSocketServer() {
        System.out.println("Starting embedded socket server on port " + SocketServer.getPort() + "...");
        socketServerThread = new Thread(() -> SocketServer.startServer());
        socketServerThread.setDaemon(true);
        socketServerThread.start();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (SocketServer.isRunning()) {
            System.out.println("Socket server started successfully!");
        } else {
            System.err.println("Warning: Socket server failed to start");
        }
    }
}
