
import java.io.*;
import java.net.Socket;

public class Client {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;
    private String currentChatType = "GROUP"; 
    private String currentRecipient = null;
    
    public Client(Socket socket, String username) {
        try {
            this.socket = socket;
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());
            
            this.username = username;
            
            out.writeObject(username);
            out.flush();
            
        } catch (IOException e) {
            closeEverything();
        }
    } 

    public void sendMessage(Message messageToSend) {
        try {
            out.writeObject(messageToSend);
            out.flush();
        } catch (IOException e) {
            closeEverything();
        }
    }
    
    public void setCurrentChatType(String type) {
        this.currentChatType = type;
    }
    
    public void setCurrentRecipient(String recipient) {
        this.currentRecipient = recipient;
    }

    public void listenForMessage(ChatArea chatArea){
        new Thread(() -> {
            Message msgFromServer;
            try {
                while ((msgFromServer = (Message) in.readObject()) != null) {
                    final String sender = msgFromServer.getSender();
                    final String currentTime = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
                    
                    if (msgFromServer instanceof TextMessage) {
                        TextMessage textMsg = (TextMessage) msgFromServer;
                        chatArea.routeReceivedMessage(sender, textMsg.getText(), currentTime ,msgFromServer.getChatType());
                    } 
                    else if (msgFromServer instanceof ImageMessage) {
                        ImageMessage imgMsg = (ImageMessage) msgFromServer;
                        chatArea.routeReceivedImage(sender, imgMsg.getFileData(), currentTime, msgFromServer.getChatType());      
                    }
                    else if (msgFromServer instanceof FileMessage) {
                        FileMessage fileMsg = (FileMessage) msgFromServer;
                        chatArea.routeReceivedFile(sender, fileMsg.getFileData(), fileMsg.getFileName(), currentTime, msgFromServer.getChatType());
                    }
                }
            } catch (Exception e) {
                chatArea.routeReceivedMessage("SERVER", "Connection lost!", 
                    java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")), "GROUP");
                closeEverything();
            }
        }).start();
    }
    
    public void closeEverything() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public String getUsername() {
        return username;
    }
}