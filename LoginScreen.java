import java.io.IOException;
import java.net.Socket;
import static javafx.application.Application.STYLESHEET_MODENA;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class LoginScreen {

    private final ChatApp app;
    private Scene scene;

    public LoginScreen(ChatApp app) {
        this.app = app;
        createScreen();
    }

    private void createScreen() {

        // إضافة true لتحميل الصورة في الخلفية بدون تجميد البرنامج
        Image leftImage = new Image("https://i.pinimg.com/736x/b5/fc/fe/b5fcfe133eba8e563a8c59123cb6959f.jpg", true);
        BackgroundImage bgImage = new BackgroundImage(
                leftImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, true, true)
        );
        Region leftSide = new Region();
        leftSide.setBackground(new Background(bgImage));
        HBox.setHgrow(leftSide, Priority.ALWAYS);

        VBox rightSide = new VBox(40);
        rightSide.setAlignment(Pos.CENTER);
        rightSide.setPrefWidth(1021);
        rightSide.setPadding(new Insets(40));
        rightSide.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));

        Label lbl = new Label("Log In");
        lbl.setFont(Font.font(STYLESHEET_MODENA, FontWeight.BOLD, 50));
        lbl.setTranslateY(-60);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(20);
        grid.setVgap(30);

        TextField t1 = new TextField();
        PasswordField t2 = new PasswordField();
        t2.setMinWidth(440);

        grid.add(new Label("User name"), 0, 0);
        grid.add(t1, 1, 0);
        grid.add(new Label("Password"), 0, 1);
        grid.add(t2, 1, 1);

        Button btn1 = new Button("Log In");
        btn1.setTextFill(Color.WHITE);
        btn1.setPrefSize(550, 40);
        btn1.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        btn1.setBackground(new Background(new BackgroundFill(Color.valueOf("#89a9e3"), new CornerRadii(20), Insets.EMPTY)));

        Label lblError = new Label();
        lblError.setTextFill(Color.RED);
        grid.add(lblError, 0, 3, 2, 1);

        btn1.setOnAction(e -> {
            if (t1.getText().isEmpty() || t2.getText().isEmpty()) {
                lblError.setText("Please fill all fields!");
                lblError.setTextFill(Color.RED);
            } else {
                boolean isValid = DatabaseConnection.validateUser(t1.getText(), t2.getText());

                if (isValid) {
                    try {
                        Socket socket = new Socket("localhost", 1234);
                        Client client = new Client(socket, t1.getText());
                        app.setClient(client);
                        app.showChatScreen(t1.getText());
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        lblError.setText("Connection Error: " + ex.getMessage());
                    }
                } else {
                    lblError.setText("Username or password isn't correct.");
                }
            }
        });

        t1.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case DOWN, ENTER -> t2.requestFocus();
            }
        });

        t2.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP -> t1.requestFocus();
                case DOWN -> btn1.requestFocus();
                case ENTER -> btn1.fire();
            }
        });

        btn1.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP -> t2.requestFocus();
                case ENTER -> btn1.fire();
            }
        });

        // Hyperlinks
        Text signLog = new Text("Don't have an account? ");
        Hyperlink hBack = new Hyperlink("Sign Up");
        hBack.setOnAction(e -> app.showSignUpScreen());
        HBox signn = new HBox(15);
        signn.getChildren().addAll(signLog, hBack);
        signn.setAlignment(Pos.CENTER);

        Text guestSign = new Text("You are using a temporary session. Please note that all chats and data will be permanently deleted once the session ends");
        Hyperlink h3 = new Hyperlink("Guest");
        guestSign.setWrappingWidth(400);
        h3.setOnAction(e -> app.showGuestScreen());

        HBox guestt = new HBox(15);
        guestt.getChildren().addAll(guestSign, h3);
        guestt.setAlignment(Pos.CENTER);

        VBox options = new VBox(8);
        options.getChildren().addAll(guestt, signn);
        rightSide.getChildren().addAll(lbl, grid, btn1, options);

        HBox mainLayout = new HBox(leftSide, rightSide);
        this.scene = new Scene(mainLayout, 1440, 1024);
    }

    public Scene getScene() {
        return scene;
    }
}