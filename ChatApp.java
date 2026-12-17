
import javafx.application.Application;
import javafx.stage.Stage;

public class ChatApp extends Application {

    private Stage primaryStage;
    private Client client;

    private ChatList chatList;
    private ChatArea chatArea;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showWelcomeScreen();
    }

    public void showWelcomeScreen() {
        WelcomeScreen screen = new WelcomeScreen(this);
        primaryStage.setScene(screen.getScene());
        primaryStage.setTitle("Welcome");
        primaryStage.show();
    }

    public void showLoginScreen() {
        LoginScreen screen = new LoginScreen(this);
        primaryStage.setScene(screen.getScene());
    }

    public void showSignUpScreen() {
        SignUpScreen screen = new SignUpScreen(this);
        primaryStage.setScene(screen.getScene());
    }

    public void showGuestScreen() {
        GuestScreen screen = new GuestScreen(this);
        primaryStage.setScene(screen.getScene());
    }

    public void endGSession() {
        endGSession screen = new endGSession(this);
        primaryStage.setScene(screen.getScene());
    }

    public void showChatScreen(String username) {
        ChatScreen screen = new ChatScreen(this, username);

        this.chatList = screen.getChatList();
        this.chatArea = screen.getChatArea();

        primaryStage.setScene(screen.getScene());
        primaryStage.setTitle("Emy Chat - " + username);
    }

    public ChatList getChatList() {
        return this.chatList;
    }

    public ChatArea getChatArea() {
        return this.chatArea;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Client getClient() {
        return this.client;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
