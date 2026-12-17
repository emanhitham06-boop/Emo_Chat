
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.util.HashMap;

  

    public class ChatArea {

        private final BorderPane root;
        private final Label headerName;
        private final Circle headerProfile;
        private final ScrollPane scrollPane;
        private HashMap<String, VBox> chatBoxes;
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
            chatHeader.setStyle("-fx-background-color:#ceeaf300; -fx-background-radius: 0 0 5 5;");
            headerProfile = new Circle(22, Color.GRAY);
            headerName = new Label(" ");
            headerName.setFont(Font.font("Inter", FontWeight.BOLD, 20));
            chatHeader.getChildren().addAll(headerProfile, headerName);

            // First Screen appears only one time
            VBox Welcome = new VBox(10);
            Welcome.setAlignment(Pos.CENTER);

            Text Wel = new Text("Welcome to Emy Chat");
            Wel.setFill(Color.SILVER);
            Wel.setFont(Font.font("Inter", FontWeight.BOLD, 24));
            Welcome.getChildren().add(Wel);

            chatBoxes.put("", Welcome);

            scrollPane = new ScrollPane(Welcome);
            scrollPane.vvalueProperty().bind(Welcome.heightProperty());
            scrollPane.setFitToWidth(true);

            loadChatHistory();

            // Send Bar
            Button btnSend = new Button("Send");
            btnSend.setMinWidth(100);
            TextField txtMessage = new TextField();
            HBox.setHgrow(txtMessage, Priority.ALWAYS);
            txtMessage.setPromptText("Type your message...");
            btnSend.setOnAction(e -> {
                String text = txtMessage.getText();
                if (!text.trim().isEmpty()) {
                    if (app.getClient() != null) {
                        String chatType = (currentActiveChat.equals("General")) ? "GROUP" : "PRIVATE";
                        String recipient = (currentActiveChat.equals("General")) ? null : currentActiveChat;

                        TextMessage textMessage = new TextMessage(app.getClient().getUsername(), chatType, recipient, text);
                        app.getClient().sendMessage(textMessage);
                    }
                    String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
                    chatBoxes.get(currentActiveChat).getChildren().add(transMessage(text, currentTime));
                    txtMessage.clear();
                }
            });
            txtMessage.setOnKeyPressed(event -> {
                if (event.getCode().toString().equals("ENTER")) {
                    btnSend.fire();
                }
            });

            Button btnAttach = new Button("📎");
            btnAttach.setOnAction(e -> {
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

                        String chatType = (currentActiveChat.equals("General")) ? "GROUP" : "PRIVATE";
                        String recipient = (currentActiveChat.equals("General")) ? null : currentActiveChat;
                        ImageMessage imgMsg = new ImageMessage(app.getClient().getUsername(), chatType, recipient, fileData, fileName);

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
                javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                fileChooser.setTitle("Choose a Document");
                java.io.File selectedFile = fileChooser.showOpenDialog(null);

                if (selectedFile != null) {
                    try {
                        byte[] fileData = java.nio.file.Files.readAllBytes(selectedFile.toPath());
                        String fileName = selectedFile.getName();

                        String chatType = (currentActiveChat.equals("General")) ? "GROUP" : "PRIVATE";
                        String recipient = (currentActiveChat.equals("General")) ? null : currentActiveChat;

                        FileMessage fileMsg = new FileMessage(app.getClient().getUsername(), chatType, recipient, fileData, fileName);
                        app.getClient().sendMessage(fileMsg);

                        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
                        chatBoxes.get(currentActiveChat).getChildren().add(transFile(fileName, fileData, currentTime));

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            EmojiPicker emojiPicker = new EmojiPicker(txtMessage);
            Button btnEmoji = emojiPicker.getEmojiButton();

            sendBar = new HBox(10);
            sendBar.getChildren().addAll(btnAttach, btnFile, btnEmoji, txtMessage, btnSend);
            sendBar.setPadding(new Insets(10));

            root.setCenter(scrollPane);
        }

        public void switchChat(String contactName, Color profileColor) {
            this.currentActiveChat = contactName;
            headerName.setText(contactName);
            headerProfile.setFill(profileColor);

            if (root.getTop() == null) {
                root.setTop(chatHeader);
            }
            if (root.getBottom() == null) {
                root.setBottom(sendBar);
            }

            if (!chatBoxes.containsKey(contactName)) {
                chatBoxes.put(contactName, new VBox(10));
            }

            VBox activeBox = chatBoxes.get(contactName);
            scrollPane.setContent(activeBox);
            scrollPane.vvalueProperty().unbind();
            scrollPane.vvalueProperty().bind(activeBox.heightProperty());
        }

        public void routeReceivedMessage(String sender, String content, String time, String chatType) {
            javafx.application.Platform.runLater(() -> {
                String targetChat = (chatType != null && chatType.equals("PRIVATE")) ? sender : "General";

                if (sender.equals("SERVER")) {
                    targetChat = "General";
                }

                if (!chatBoxes.containsKey(targetChat)) {
                    chatBoxes.put(targetChat, new VBox(10));
                }

                if (sender.equals("SERVER")) {
                    Text tt = new Text(content);
                    tt.setFill(Color.GRAY);
                    tt.setStyle("-fx-font-size: 12px; -fx-font-style: italic;");

                    HBox serverMsgContainer = new HBox(tt);
                    serverMsgContainer.setAlignment(Pos.CENTER); 
                    serverMsgContainer.setPadding(new Insets(5, 0, 5, 0));

                    chatBoxes.get(targetChat).getChildren().add(serverMsgContainer);
                }
             else {
                chatBoxes.get(targetChat).getChildren().add(recMessage(sender, content, time));
            }

            if (!targetChat.equals(currentActiveChat)) {
                if (app.getChatList() != null) {
                    app.getChatList().incrementUnreadCount(targetChat);
                }
            }
        }
    

    );
    }

    public void routeReceivedImage(String sender, byte[] imageData, String time, String chatType) {
        javafx.application.Platform.runLater(() -> {
            String targetChat = (chatType != null && chatType.equals("PRIVATE")) ? sender : "General";
            if (!chatBoxes.containsKey(targetChat)) {
                chatBoxes.put(targetChat, new VBox(10));
            }
            chatBoxes.get(targetChat).getChildren().add(recImage(sender, imageData, time));

            // تشيك الإشعارات للصور
            if (!targetChat.equals(currentActiveChat)) {
                if (app.getChatList() != null) {
                    app.getChatList().incrementUnreadCount(targetChat);
                }
            }
        });
    }

    public void routeReceivedFile(String sender, byte[] fileData, String fileName, String time, String chatType) {
        javafx.application.Platform.runLater(() -> {
            String targetChat = (chatType != null && chatType.equals("PRIVATE")) ? sender : "General";
            if (!chatBoxes.containsKey(targetChat)) {
                chatBoxes.put(targetChat, new VBox(10));
            }
            chatBoxes.get(targetChat).getChildren().add(recFile(sender, fileName, fileData, time));

            if (!targetChat.equals(currentActiveChat)) {
                if (app.getChatList() != null) {
                    app.getChatList().incrementUnreadCount(targetChat);
                }
            }
        });
    }

    public String getCurrentActiveChat() {
        return this.currentActiveChat;
    }

    private HBox transMessage(String text, String date) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(Pos.CENTER_RIGHT);
        Text msgContent = new Text(text);
        msgContent.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        if (text.length() > 50) {
            msgContent.setWrappingWidth(400);
        }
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
        if (text.length() > 50) {
            msgContent.setWrappingWidth(400);
        }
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

        javafx.scene.image.Image img = new javafx.scene.image.Image(new java.io.ByteArrayInputStream(imageData));
        javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(img);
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
        javafx.scene.image.Image img = new javafx.scene.image.Image(new java.io.ByteArrayInputStream(imageData));
        javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(img);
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
            try {
                java.io.FileOutputStream fos = new java.io.FileOutputStream(saveLocation);
                fos.write(fileData);
                fos.close();
                System.out.println("تم تحميل الملف بنجاح!");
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

    private void loadChatHistory() {
        java.util.ArrayList<Object[]> history = DatabaseConnection.getMessageHistory();

        for (Object[] item : history) {
            Message msg = (Message) item[0];
            String time = (String) item[1];
            String sender = msg.getSender();

            String targetChat = "General";
            if (msg.getChatType().equals("PRIVATE")) {
                targetChat = sender.equals(loggedInUser) ? msg.getRecipient() : sender;
            }
            if (!chatBoxes.containsKey(targetChat)) {
                chatBoxes.put(targetChat, new VBox(10));
            }
            VBox box = chatBoxes.get(targetChat);
            if (msg instanceof TextMessage) {
                TextMessage tm = (TextMessage) msg;
                if (sender.equals("SERVER")) {
                    Text serverText = new Text(tm.getText());
                    serverText.setFill(Color.GREY);
                    box.getChildren().add(serverText);
                } else if (sender.equals(loggedInUser)) {
                    box.getChildren().add(transMessage(tm.getText(), time));
                } else {
                    box.getChildren().add(recMessage(sender, tm.getText(), time));
                }
            } else if (msg instanceof ImageMessage) {
                ImageMessage im = (ImageMessage) msg;
                if (sender.equals(loggedInUser)) {
                    box.getChildren().add(transImage(im.getFileData(), time));
                } else {
                    box.getChildren().add(recImage(sender, im.getFileData(), time));
                }
            } else if (msg instanceof FileMessage) {
                FileMessage fm = (FileMessage) msg;
                if (sender.equals(loggedInUser)) {
                    box.getChildren().add(transFile(fm.getFileName(), fm.getFileData(), time));
                } else {
                    box.getChildren().add(recFile(sender, fm.getFileName(), fm.getFileData(), time));
                }
            }
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
