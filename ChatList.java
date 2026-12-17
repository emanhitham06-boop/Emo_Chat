
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

public class ChatList {

    private final VBox leftSide;
    private VBox accountsList;
    private final TextField searchField;
    private Label menuIcon;
    private ContextMenu contextMenu;
    private final java.util.ArrayList<String> allContacts;
    private final ChatApp app;
    private final ChatArea chatArea;
    private HBox generalItem;
    private static int contactCounter = 0;
    private static final int[] unreadCounters = new int[51];
    private final java.util.HashMap<String, Integer> contactIds = new java.util.HashMap<>();
    private final java.util.HashMap<String, Label> badgeLabels = new java.util.HashMap<>();
    private final java.util.HashMap<String, StackPane> badgeContainers = new java.util.HashMap<>();

    public ChatList(ChatApp app, String User, ChatArea chatArea) {
        this.app = app;
        this.chatArea = chatArea;

        leftSide = new VBox();
        leftSide.setPrefWidth(400);
        leftSide.setStyle("-fx-background-color: #8FADE5;");

        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-border-color: transparent transparent #000000 transparent; -fx-border-width: 1;");

        //menu &search
        menuIcon = new Label("\u2630");
        menuIcon.setStyle("-fx-font-size: 24px; -fx-text-fill: #ffffff; -fx-cursor: hand;");

        searchField = new TextField();
        searchField.setPromptText("\uD83D\uDD0D search");
        searchField.setStyle("-fx-background-radius: 20; -fx-background-color: #f4f6fa;");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        topBar.getChildren().addAll(menuIcon, searchField);

        // Accounts List
        accountsList = new VBox();

        // General for group chat
        generalItem = createItems("General", true);  // true تعني المحدد افتراضياً
        generalItem.setOnMouseClicked(e -> handleContactClick("General", generalItem));
        accountsList.getChildren().add(generalItem);

        // users fom database
        allContacts = DatabaseConnection.getAllUsersFromDB();

        for (String contact : allContacts) {
            if (!contact.equalsIgnoreCase(User) && !contact.equalsIgnoreCase("General")) {
                if (contactCounter < 51) {
                    contactIds.put(contact, contactCounter++); // بنديله الرقم الستاتيك هنا
                }
                addContactToList(contact);

                contactIds.put("General", contactCounter++);

            }
        }

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            accountsList.getChildren().clear();
            accountsList.getChildren().add(generalItem);

            for (String contact : allContacts) {
                if (!contact.equalsIgnoreCase(User) && !contact.equalsIgnoreCase("General")
                        && contact.toLowerCase().contains(newVal.toLowerCase())) {
                    addContactToList(contact);
                }
            }
        });

        ScrollPane leftScroll = new ScrollPane(accountsList);
        leftScroll.setFitToWidth(true);
        leftScroll.setPannable(true);
        leftScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        leftScroll.setStyle("-fx-background: white; -fx-background-color: white;");
        VBox.setVgrow(leftScroll, Priority.ALWAYS);
        leftSide.getChildren().addAll(topBar, leftScroll);

        // Menu Setup 
        contextMenu = new ContextMenu();
        HBox profileHeader = new HBox(10, new Circle(15, Color.LIGHTGRAY), new Label(User));
        profileHeader.setAlignment(Pos.CENTER_LEFT);
        profileHeader.setPadding(new Insets(10));
        CustomMenuItem profileItem = new CustomMenuItem(profileHeader);

        MenuItem logoutItem = new MenuItem("Log Out");
        logoutItem.setStyle("-fx-text-fill: red;");
        logoutItem.setOnAction(e -> {
            app.showWelcomeScreen();
        });

        contextMenu.getItems().addAll(profileItem, new SeparatorMenuItem(), logoutItem);
        menuIcon.setOnMouseClicked(e -> contextMenu.show(menuIcon, e.getScreenX(), e.getScreenY()));
    }

    // Click on CONTACT
private void handleContactClick(String contact, HBox contactItem) {
    for (javafx.scene.Node node : accountsList.getChildren()) {
        node.setStyle("-fx-background-color: white;");
    }
    contactItem.setStyle("-fx-background-color: #eef2f9;");
    
    Color circleColor = Color.GRAY; // لون افتراضي كأمان
    if (contactItem.getChildren().get(0) instanceof HBox) {
        HBox leftSection = (HBox) contactItem.getChildren().get(0);
        if (!leftSection.getChildren().isEmpty() && leftSection.getChildren().get(0) instanceof Circle) {
            circleColor = (Color) ((Circle) leftSection.getChildren().get(0)).getFill();
        }
    } else if (contactItem.getChildren().get(0) instanceof Circle) {
        circleColor = (Color) ((Circle) contactItem.getChildren().get(0)).getFill();
    }

    if (chatArea != null) {
        chatArea.switchChat(contact, circleColor);
    }

    if (app.getClient() != null) {
        if (contact.equals("General")) {
            app.getClient().setCurrentChatType("GROUP");
            app.getClient().setCurrentRecipient(null);
        } else {
            app.getClient().setCurrentChatType("PRIVATE");
            app.getClient().setCurrentRecipient(contact);
        }
    }

    Integer id = contactIds.get(contact);
    if (id != null) {
        unreadCounters[id] = 0; 
        StackPane container = badgeContainers.get(contact);
        if (container != null) {
            container.setVisible(false); 
        }
    }
}
    
public void incrementUnreadCount(String contactName) {
    Integer id = contactIds.get(contactName);
    if (id != null) {
        unreadCounters[id]++; 
        
        javafx.application.Platform.runLater(() -> {
            Label label = badgeLabels.get(contactName);
            StackPane container = badgeContainers.get(contactName);
            
            if (label != null && container != null) {
                label.setText(String.valueOf(unreadCounters[id]));
                if (unreadCounters[id] > 0) {
                    container.setVisible(true); 
                }
            }
        });
    }
}

public String getCurrentActiveChat() {
    return chatArea != null ? chatArea.getCurrentActiveChat() : "";
}

public HBox createItems(String name, boolean isSelected) {
    HBox leftSection = new HBox(15, new Circle(20, Color.GRAY), new Label(name));
    leftSection.setAlignment(Pos.CENTER_LEFT);
    HBox.setHgrow(leftSection, Priority.ALWAYS);

    StackPane badgeContainer = new StackPane();
    badgeContainer.setVisible(false); 
    
    Circle badgeCircle = new Circle(10, Color.RED);
    Label badgeLabel = new Label("0");
    badgeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;");
    badgeContainer.getChildren().addAll(badgeCircle, badgeLabel);

    badgeLabels.put(name, badgeLabel);
    badgeContainers.put(name, badgeContainer);

    HBox item = new HBox();
    item.setAlignment(Pos.CENTER_LEFT);
    item.setPadding(new Insets(10));
    item.setStyle(isSelected ? "-fx-background-color: #eef2f9;" : "-fx-background-color: white;");
    
    item.getChildren().addAll(leftSection, badgeContainer);
    return item;
}

    private void addContactToList(String contact) {
        HBox contactItem = createItems(contact, false);
        contactItem.setOnMouseEntered(e -> {
            if (!contactItem.getStyle().contains("#eef2f9")) {
                contactItem.setStyle("-fx-background-color: #f8f9fa; -fx-cursor: hand;");
            }
        });

        contactItem.setOnMouseExited(e -> {
            if (!contactItem.getStyle().contains("#eef2f9")) {
                contactItem.setStyle("-fx-background-color: white;");
            }
        });
        contactItem.setOnMouseClicked(e -> handleContactClick(contact, contactItem));
        accountsList.getChildren().add(contactItem);
    }

    public void refreshContactList(String searchText, java.util.ArrayList<String> allContacts, String User) {
        accountsList.getChildren().clear();
        accountsList.getChildren().add(generalItem);
        for (String contact : allContacts) {
            if (!contact.equalsIgnoreCase(User) && !contact.equalsIgnoreCase("General")
                    && contact.toLowerCase().contains(searchText.toLowerCase())) {
                addContactToList(contact);
            }
        }
    }

    public VBox getLeftSide() {
        return leftSide;
    }

    public VBox getAccountsList() {
        return accountsList;
    }

    public VBox getRoot() {

        return leftSide;
    }
}
