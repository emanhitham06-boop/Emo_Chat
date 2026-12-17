import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class server {
    private final ServerSocket serverSocket;

    public server(ServerSocket serverSocket) { 
        this.serverSocket = serverSocket;
    }

    public void startServer() {
        try {
            System.out.println("Server is running and waiting for clients...");
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("A new client has connected!");

                ClientHandler clientHandler = new ClientHandler(socket);

                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        } catch (IOException e) {
            closeServerSocket();
        }
    }

    public void closeServerSocket() {
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
        }
    }

    public static void main(String[] args) throws IOException {
        // فتح المنفذ 1234
        ServerSocket serverSocket = new ServerSocket(1234);
        server server = new server(serverSocket);
        server.startServer();
    }
}