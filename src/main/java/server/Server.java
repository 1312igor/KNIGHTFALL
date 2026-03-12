package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Server {
    private static final int PORT = 12345;
    private List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());
    private int playerCount = 0;

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Game Server started on port " + PORT);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            if (clients.size() < 2) {
                playerCount++;
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress() + " as Player " + playerCount);
                ClientHandler clientHandler = new ClientHandler(clientSocket, this, playerCount);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            } else {
                System.out.println("Connection refused: Server is full.");
                clientSocket.close();
            }
        }
    }

    public void broadcastPosition(double x, double y, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendPosition(x, y);
            }
        }
    }

    public void broadcastBullet(double x, double y, double vx, double vy, double red, double green, double blue, ClientHandler sender) {
        System.out.println("[SERVER] BROADCASTING BULLET: r=" + red + ", g=" + green + ", b=" + blue);
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendBullet(x, y, vx, vy, red, green, blue);
            }
        }
    }

    public void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
        if (clients.isEmpty()) {
            playerCount = 0;
            System.out.println("All clients disconnected. Resetting player count.");
        }
    }

    public static void main(String[] args) throws IOException {
        new Server().start();
    }
}
