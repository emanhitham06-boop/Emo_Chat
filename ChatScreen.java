import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

public class ChatScreen {
    private ChatApp app;
    private Scene scene;
    
    private ChatArea chatArea;
    private ChatList chatList;
    
    public ChatScreen(ChatApp app, String loggedInUser) {
        this.app = app;
        
        BorderPane rootKbeer = new BorderPane();
        
        this.chatArea = new ChatArea(app, loggedInUser);
        this.chatList = new ChatList(app, loggedInUser, chatArea);
        
        rootKbeer.setLeft(chatList.getRoot());
        rootKbeer.setCenter(chatArea.getRoot());
        
        if (app.getClient() != null) {
            app.getClient().listenForMessage(chatArea);
        }
        
        this.scene = new Scene(rootKbeer, 1200, 700);
    }
    
    public ChatArea getChatArea() {
        return this.chatArea;
    }

    public ChatList getChatList() {
        return this.chatList;
    }

    public Scene getScene() {
        return scene;
    }
}