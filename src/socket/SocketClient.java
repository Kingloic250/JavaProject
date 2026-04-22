package socket;

import java.io.*;
import java.net.*;

public class SocketClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String serverAddress;
    private int serverPort;

    public SocketClient(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
    }

    public boolean connect() {
        try {
            socket = new Socket(serverAddress, serverPort);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            return true;
        } catch (IOException e) {
            System.err.println("Connection failed: " + e.getMessage());
            return false;
        }
    }

    public String sendMessage(String message) {
        System.out.println("[SOCKET CLIENT] Sending message: " + message);
        try {
            out.println(message);
            System.out.println("[SOCKET CLIENT] Waiting for response...");
            String response = in.readLine();
            System.out.println("[SOCKET CLIENT] Received: " + response);
            return response;
        } catch (IOException e) {
            System.err.println("[SOCKET CLIENT] Error: " + e.getMessage());
            return "ERROR|" + e.getMessage();
        }
    }

    public void disconnect() {
        try {
            if (out != null) out.println("LOGOUT");
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public String getServerAddress() {
        return serverAddress;
    }

    public int getServerPort() {
        return serverPort;
    }
}
