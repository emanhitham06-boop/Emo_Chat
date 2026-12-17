
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
    public static ArrayList<ClientHandler> clientHandlers = new ArrayList<>();
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String clientUsername;

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());
            
            this.clientUsername = (String) in.readObject();
            clientHandlers.add(this);
            
            TextMessage joinMsg = new TextMessage("SERVER", "GROUP", null, clientUsername + " has entered the chat!");
            broadcastMessage(joinMsg);
            
        } catch (Exception e) {
            closeEverything();
        }
    }

    @Override
    public void run() {
        Message messageFromClient;
        while (socket.isConnected()) {
            try {
                messageFromClient = (Message) in.readObject();
                String currentTime = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
                DatabaseConnection.saveMessageObject(messageFromClient, currentTime);
                if (messageFromClient.getChatType().equals("PRIVATE")) {
                    sendPrivateMessage(messageFromClient, messageFromClient.getRecipient());
                } else {
                    broadcastMessage(messageFromClient);
                }
                
            } catch (Exception e) {
                closeEverything();
                break;
            }
        }  
    }

    public void broadcastMessage(Message messageToSend) {
        for (ClientHandler clientHandler : clientHandlers) {
            try {
                if (!clientHandler.clientUsername.equals(this.clientUsername)) {
                    clientHandler.out.writeObject(messageToSend);
                    clientHandler.out.flush();
                }
            } catch (IOException e) {
                closeEverything();
            }
        }
    }
    
    public void sendPrivateMessage(Message messageToSend, String targetUser) {
        for (ClientHandler clientHandler : clientHandlers) {
            try {
                if (clientHandler.clientUsername.equals(targetUser)) {
                    clientHandler.out.writeObject(messageToSend);
                    clientHandler.out.flush();
                    break;
                }
            } catch (IOException e) {
                closeEverything();
            }
        }
    }

    public void removeClientHandler() {
        clientHandlers.remove(this);
        TextMessage leaveMsg = new TextMessage("SERVER", "GROUP", null, clientUsername + " has left the chat!");
        broadcastMessage(leaveMsg);
    }

    public void closeEverything() {
        removeClientHandler();
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}