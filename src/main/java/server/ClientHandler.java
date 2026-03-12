package server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket clientSocket;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;
    private Server server;
    private int playerNumber;

    public ClientHandler(Socket socket, Server server, int playerNumber) {
        this.clientSocket = socket;
        this.server = server;
        this.playerNumber = playerNumber;
        try {
            this.dataInputStream = new DataInputStream(clientSocket.getInputStream());
            this.dataOutputStream = new DataOutputStream(clientSocket.getOutputStream());
            this.dataOutputStream.writeInt(playerNumber);
            this.dataOutputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            while (!clientSocket.isClosed()) {
                int messageType = dataInputStream.readInt();
                switch (messageType) {
                    case 1: // Position update
                        double x = dataInputStream.readDouble();
                        double y = dataInputStream.readDouble();
                        server.broadcastPosition(x, y, this);
                        break;
                    case 2: // Bullet fired
                        double bx = dataInputStream.readDouble();
                        double by = dataInputStream.readDouble();
                        double bvx = dataInputStream.readDouble();
                        double bvy = dataInputStream.readDouble();
                        double red = dataInputStream.readDouble();
                        double green = dataInputStream.readDouble();
                        double blue = dataInputStream.readDouble();

                        System.out.println("[SERVER] BULLET RECEIVED from P" + playerNumber + ": r=" + red + ", g=" + green + ", b=" + blue);

                        server.broadcastBullet(bx, by, bvx, bvy, red, green, blue, this);
                        break;
                }
            }
        } catch (IOException e) {
            server.removeClient(this);
            System.out.println("Client disconnected: " + clientSocket.getInetAddress().getHostAddress());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendPosition(double x, double y) {
        try {
            dataOutputStream.writeInt(1);
            dataOutputStream.writeDouble(x);
            dataOutputStream.writeDouble(y);
            dataOutputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendBullet(double x, double y, double vx, double vy, double red, double green, double blue) {
        try {
            System.out.println("[SERVER] BULLET SENT to P" + (playerNumber == 1 ? 2 : 1) + ": r=" + red + ", g=" + green + ", b=" + blue);

            dataOutputStream.writeInt(2);
            dataOutputStream.writeDouble(x);
            dataOutputStream.writeDouble(y);
            dataOutputStream.writeDouble(vx);
            dataOutputStream.writeDouble(vy);
            dataOutputStream.writeDouble(red);
            dataOutputStream.writeDouble(green);
            dataOutputStream.writeDouble(blue);
            dataOutputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
