import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

public class ChatArea {

    private final BorderPane root;
    private final Label headerName;
    private final Circle headerProfile;
    private final ScrollPane scrollPane;
    private final HashMap<String, VBox> chatBoxes;
    private String currentActiveChat = "";
    private final ChatApp app;
    private final String loggedInUser;
    private final HBox chatHeader;
    private final HBox sendBar;

    public ChatArea(ChatApp app, String loggedInUser) {
        this.app = app;
        this.loggedInUser = loggedInUser;
        root = new BorderPane();
        chatBoxes = new HashMap<>();

        chatHeader = new HBox(15);
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setPadding(new Insets(15, 20, 15, 20));
        headerProfile = new Circle(22, Color.GRAY);
        headerName = new Label(" ");
        headerName.setFont(Font.font("Inter", FontWeight.BOLD, 20));
        chatHeader.getChildren().addAll(headerProfile, headerName);

        VBox welcome = new VBox(10);
        welcome.setAlignment(Pos.CENTER);
        Text wel = new Text("Welcome to Emy Chat");
        wel.setFill(Color.SILVER);
        wel.setFont(Font.font("Inter", FontWeight.BOLD, 24));
        welcome.getChildren().add(wel);
        chatBoxes.put("", welcome);

        scrollPane = new ScrollPane(welcome);
        scrollPane.setFitToWidth(true);

        loadChatHistory();

        Button btnSend = new Button("Send");
        btnSend.setMinWidth(100);
        TextField txtMessage = new TextField();
        HBox.setHgrow(txtMessage, Priority.ALWAYS);
        txtMessage.setPromptText("Type your message...");
        btnSend.setOnAction(e -> {
            String text = txtMessage.getText();
            if (!text.trim().isEmpty() && !currentActiveChat.isEmpty()) {
                if (app.getClient() != null) {
                    TextMessage textMessage = new TextMessage(app.getClient().getUsername(), "PRIVATE", currentActiveChat, text);
                    app.getClient().sendMessage(textMessage);
                }
                String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
                chatBoxes.get(currentActiveChat).getChildren().add(transMessage(text, currentTime));
                txtMessage.clear();
            }
        });
        txtMessage.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) btnSend.fire();
        });

        Button btnAttach = new Button("📎");
        btnAttach.setOnAction(e -> {
            if (currentActiveChat.isEmpty()) return;
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Choose an Image");
            fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            java.io.File selectedFile = fileChooser.showOpenDialog(null);
            if (selectedFile != null) {
                try {
                    byte[] fileData = java.nio.file.Files.readAllBytes(selectedFile.toPath());
                    String fileName = selectedFile.getName();
                    ImageMessage imgMsg = new ImageMessage(app.getClient().getUsername(), "PRIVATE", currentActiveChat, fileData, fileName);
                    app.getClient().sendMessage(imgMsg);
                    String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
                    chatBoxes.get(currentActiveChat).getChildren().add(transImage(fileData, currentTime));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        Button btnFile = new Button("📄");
        btnFile.setOnAction(e -> {
            if (currentActiveChat.isEmpty()) return;
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Choose a Document");
            java.io.File selectedFile = fileChooser.showOpenDialog(null);
            if (selectedFile != null) {
                try {
                    byte[] fileData = java.nio.file.Files.readAllBytes(selectedFile.toPath());
                    String fileName = selectedFile.getName();
                    FileMessage fileMsg = new FileMessage(app.getClient().getUsername(), "PRIVATE", currentActiveChat, fileData, fileName);
                    app.getClient().sendMessage(fileMsg);
                    String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
                    chatBoxes.get(currentActiveChat).getChildren().add(transFile(fileName, fileData, currentTime));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        EmojiPicker emojiPicker = new EmojiPicker(txtMessage);
        sendBar = new HBox(10, btnAttach, btnFile, emojiPicker.getEmojiButton(), txtMessage, btnSend);
        sendBar.setPadding(new Insets(10));

        root.setCenter(scrollPane);
    }

    public void switchChat(String contactName, Color profileColor) {
        this.currentActiveChat = contactName;
        headerName.setText(contactName);
        headerProfile.setFill(profileColor);

        if (root.getTop() == null) root.setTop(chatHeader);
        if (root.getBottom() == null) root.setBottom(sendBar);

        chatBoxes.computeIfAbsent(contactName, k -> new VBox(10));
        VBox activeBox = chatBoxes.get(contactName);
        scrollPane.setContent(activeBox);
        scrollPane.vvalueProperty().unbind();
        scrollPane.vvalueProperty().bind(activeBox.heightProperty());
    }

    public void routeReceivedMessage(String sender, String content, String time, String chatType) {
        javafx.application.Platform.runLater(() -> {
            if (sender.equals("SERVER")) return;
            chatBoxes.computeIfAbsent(sender, k -> new VBox(10));
            chatBoxes.get(sender).getChildren().add(recMessage(sender, content, time));

            if (app.getChatList() != null) {
                app.getChatList().onMessageReceivedFrom(sender);
                if (!sender.equals(currentActiveChat)) {
                    app.getChatList().incrementUnreadCount(sender);
                }
            }
        });
    }

    public void routeReceivedImage(String sender, byte[] imageData, String time, String chatType) {
        javafx.application.Platform.runLater(() -> {
            chatBoxes.computeIfAbsent(sender, k -> new VBox(10));
            chatBoxes.get(sender).getChildren().add(recImage(sender, imageData, time));
            if (app.getChatList() != null) {
                app.getChatList().onMessageReceivedFrom(sender);
                if (!sender.equals(currentActiveChat)) app.getChatList().incrementUnreadCount(sender);
            }
        });
    }

    public void routeReceivedFile(String sender, byte[] fileData, String fileName, String time, String chatType) {
        javafx.application.Platform.runLater(() -> {
            chatBoxes.computeIfAbsent(sender, k -> new VBox(10));
            chatBoxes.get(sender).getChildren().add(recFile(sender, fileName, fileData, time));
            if (app.getChatList() != null) {
                app.getChatList().onMessageReceivedFrom(sender);
                if (!sender.equals(currentActiveChat)) app.getChatList().incrementUnreadCount(sender);
            }
        });
    }

    public String getCurrentActiveChat() { return this.currentActiveChat; }

    private void loadChatHistory() {
        java.util.ArrayList<Object[]> history = DatabaseConnection.getMessageHistory();
        for (Object[] item : history) {
            Message msg = (Message) item[0];
            String time = (String) item[1];
            String sender = msg.getSender();
            if (!"PRIVATE".equals(msg.getChatType()) || sender.equals("SERVER")) continue;

            if (!sender.equals(loggedInUser) && !loggedInUser.equals(msg.getRecipient())) continue;
            String otherUser = sender.equals(loggedInUser) ? msg.getRecipient() : sender;
            if (otherUser == null) continue;

            chatBoxes.computeIfAbsent(otherUser, k -> new VBox(10));
            VBox box = chatBoxes.get(otherUser);

            if (msg instanceof TextMessage tm) {
                box.getChildren().add(sender.equals(loggedInUser)
                    ? transMessage(tm.getText(), time)
                    : recMessage(sender, tm.getText(), time));
            } else if (msg instanceof ImageMessage im) {
                box.getChildren().add(sender.equals(loggedInUser)
                    ? transImage(im.getFileData(), time)
                    : recImage(sender, im.getFileData(), time));
            } else if (msg instanceof FileMessage fm) {
                box.getChildren().add(sender.equals(loggedInUser)
                    ? transFile(fm.getFileName(), fm.getFileData(), time)
                    : recFile(sender, fm.getFileName(), fm.getFileData(), time));
            }
        }
    }

    private HBox transMessage(String text, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_RIGHT);
        Text msgContent = new Text(text);
        msgContent.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        if (text.length() > 50) msgContent.setWrappingWidth(400);
        Text msgTime = new Text(date);
        msgTime.setFill(Color.GRAY);
        msgTime.setFont(Font.font(10));
        vbox.getChildren().addAll(msgContent, msgTime);
        vbox.setPadding(new Insets(10));
        vbox.setBackground(new Background(new BackgroundFill(Color.valueOf("#D8E5FF"), new CornerRadii(20, 20, 0, 20, false), Insets.EMPTY)));
        HBox container = new HBox(vbox);
        container.setAlignment(Pos.CENTER_RIGHT);
        container.setPadding(new Insets(5));
        return container;
    }

    private HBox recMessage(String User, String text, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_LEFT);
        Text user = new Text(User);
        user.setFill(Color.GRAY);
        user.setFont(Font.font(10));
        Text msgContent = new Text(text);
        msgContent.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        if (text.length() > 50) msgContent.setWrappingWidth(400);
        Text msgTime = new Text(date);
        msgTime.setFill(Color.GRAY);
        msgTime.setFont(Font.font(10));
        vbox.getChildren().addAll(user, msgContent, msgTime);
        vbox.setPadding(new Insets(10));
        vbox.setStyle("-fx-background-color: white; -fx-background-radius: 20 20 20 0; -fx-border-color: #FFF0E8; -fx-border-radius: 20 20 20 0; -fx-border-width: 2;");
        HBox container = new HBox(vbox);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(5, 10, 5, 10));
        return container;
    }

    private HBox transImage(byte[] imageData, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_RIGHT);
        javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(new java.io.ByteArrayInputStream(imageData)));
        imgView.setFitWidth(250);
        imgView.setPreserveRatio(true);
        Text msgTime = new Text(date);
        msgTime.setFill(Color.GRAY);
        msgTime.setFont(Font.font(10));
        vbox.getChildren().addAll(imgView, msgTime);
        vbox.setPadding(new Insets(10));
        vbox.setBackground(new Background(new BackgroundFill(Color.valueOf("#D8E5FF"), new CornerRadii(20, 20, 0, 20, false), Insets.EMPTY)));
        HBox container = new HBox(vbox);
        container.setAlignment(Pos.CENTER_RIGHT);
        container.setPadding(new Insets(5));
        return container;
    }

    private HBox recImage(String User, byte[] imageData, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_LEFT);
        Text user = new Text(User);
        user.setFill(Color.GRAY);
        user.setFont(Font.font(10));
        javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(new java.io.ByteArrayInputStream(imageData)));
        imgView.setFitWidth(250);
        imgView.setPreserveRatio(true);
        Text msgTime = new Text(date);
        msgTime.setFill(Color.GRAY);
        msgTime.setFont(Font.font(10));
        vbox.getChildren().addAll(user, imgView, msgTime);
        vbox.setPadding(new Insets(10));
        vbox.setStyle("-fx-background-color: white; -fx-background-radius: 20 20 20 0; -fx-border-color: #FFF0E8; -fx-border-radius: 20 20 20 0; -fx-border-width: 2;");
        HBox container = new HBox(vbox);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(5, 10, 5, 10));
        return container;
    }

    private void downloadFile(String fileName, byte[] fileData) {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setInitialFileName(fileName);
        java.io.File saveLocation = fileChooser.showSaveDialog(null);
        if (saveLocation != null) {
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(saveLocation)) {
                fos.write(fileData);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private HBox transFile(String fileName, byte[] fileData, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_RIGHT);
        Button fileBtn = new Button("📄 " + fileName + " (Click to save)");
        fileBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: blue; -fx-underline: true; -fx-cursor: hand;");
        fileBtn.setOnAction(e -> downloadFile(fileName, fileData));
        Text msgTime = new Text(date);
        msgTime.setFill(Color.GRAY);
        msgTime.setFont(Font.font(10));
        vbox.getChildren().addAll(fileBtn, msgTime);
        vbox.setPadding(new Insets(10));
        vbox.setBackground(new Background(new BackgroundFill(Color.valueOf("#D8E5FF"), new CornerRadii(20, 20, 0, 20, false), Insets.EMPTY)));
        HBox container = new HBox(vbox);
        container.setAlignment(Pos.CENTER_RIGHT);
        container.setPadding(new Insets(5));
        return container;
    }

    private HBox recFile(String User, String fileName, byte[] fileData, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_LEFT);
        Text user = new Text(User);
        user.setFill(Color.GRAY);
        user.setFont(Font.font(10));
        Button fileBtn = new Button("📄 " + fileName + " (Click to save)");
        fileBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: blue; -fx-underline: true; -fx-cursor: hand;");
        fileBtn.setOnAction(e -> downloadFile(fileName, fileData));
        Text msgTime = new Text(date);
        msgTime.setFill(Color.GRAY);
        msgTime.setFont(Font.font(10));
        vbox.getChildren().addAll(user, fileBtn, msgTime);
        vbox.setPadding(new Insets(10));
        vbox.setStyle("-fx-background-color: white; -fx-background-radius: 20 20 20 0; -fx-border-color: #FFF0E8; -fx-border-radius: 20 20 20 0; -fx-border-width: 2;");
        HBox container = new HBox(vbox);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(5, 10, 5, 10));
        return container;
    }

    public BorderPane getRoot() { return root; }
}