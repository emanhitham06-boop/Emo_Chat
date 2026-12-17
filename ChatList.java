import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.util.*;

public class ChatList {

    private final VBox leftSide;
    private final VBox accountsList;
    private final TextField searchField;
    private final ChatApp app;
    private final ChatArea chatArea;
    private final String loggedInUser;
    private final network socialNetwork = new network();

    private boolean showingFriendsTab = false;
    private boolean showingSpamList = false; // للتحكم في فتح وقفل قائمة السبام
    private final Set<String> spamSenders = new LinkedHashSet<>();
    private final HashMap<String, Integer> unreadCounters = new HashMap<>();
    private final HashMap<String, Label> badgeLabels = new HashMap<>();
    private final HashMap<String, StackPane> badgeContainers = new HashMap<>();

    private final Button btnChatsTab;
    private final Button btnFriendsTab;

    public ChatList(ChatApp app, String User, ChatArea chatArea) {
        this.app = app;
        this.loggedInUser = User;
        this.chatArea = chatArea;

        socialNetwork.loadFromDatabase(loggedInUser);
        loadSpamSendersFromHistory();

        leftSide = new VBox();
        leftSide.setPrefWidth(400);
        leftSide.setStyle("-fx-background-color: #8FADE5;");

        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));

        Label menuIcon = new Label("\u2630");
        menuIcon.setStyle("-fx-font-size: 24px; -fx-text-fill: #ffffff; -fx-cursor: hand;");

        searchField = new TextField();
        searchField.setPromptText("\uD83D\uDD0D search");
        searchField.setStyle("-fx-background-radius: 20; -fx-background-color: #f4f6fa;");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        topBar.getChildren().addAll(menuIcon, searchField);

        btnChatsTab = new Button("Chats");
        btnFriendsTab = new Button("Friends");
        btnChatsTab.setMaxWidth(Double.MAX_VALUE);
        btnFriendsTab.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnChatsTab, Priority.ALWAYS);
        HBox.setHgrow(btnFriendsTab, Priority.ALWAYS);

        HBox tabsBar = new HBox(5, btnChatsTab, btnFriendsTab);
        tabsBar.setPadding(new Insets(0, 15, 10, 15));

        btnChatsTab.setOnAction(e -> {
            showingFriendsTab = false;
            socialNetwork.loadFromDatabase(loggedInUser);
            loadSpamSendersFromHistory();
            updateTabStyles();
            renderCurrentView();
        });
        btnFriendsTab.setOnAction(e -> {
            showingFriendsTab = true;
            socialNetwork.loadFromDatabase(loggedInUser);
            updateTabStyles();
            renderCurrentView();
        });

        accountsList = new VBox(2);
        ScrollPane leftScroll = new ScrollPane(accountsList);
        leftScroll.setFitToWidth(true);
        leftScroll.setStyle("-fx-background: white; -fx-background-color: white;");
        VBox.setVgrow(leftScroll, Priority.ALWAYS);

        leftSide.getChildren().addAll(topBar, tabsBar, leftScroll);

        ContextMenu contextMenu = new ContextMenu();
        HBox profileHeader = new HBox(10, new Circle(15, Color.LIGHTGRAY), new Label(User));
        profileHeader.setAlignment(Pos.CENTER_LEFT);
        profileHeader.setPadding(new Insets(10));
        MenuItem logoutItem = new MenuItem("Log Out");
        logoutItem.setStyle("-fx-text-fill: red;");
        logoutItem.setOnAction(e -> app.showWelcomeScreen());
        contextMenu.getItems().addAll(new CustomMenuItem(profileHeader), new SeparatorMenuItem(), logoutItem);
        menuIcon.setOnMouseClicked(e -> contextMenu.show(menuIcon, e.getScreenX(), e.getScreenY()));

        searchField.textProperty().addListener((obs, oldVal, newVal) -> renderCurrentView());

        updateTabStyles();
        renderCurrentView();
    }

    private void updateTabStyles() {
        String active = "-fx-background-color: white; -fx-text-fill: #1565C0; -fx-font-weight: bold; -fx-background-radius: 15;";
        String inactive = "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-color: white; -fx-border-radius: 15;";
        btnChatsTab.setStyle(showingFriendsTab ? inactive : active);
        btnFriendsTab.setStyle(showingFriendsTab ? active : inactive);
    }

    private void loadSpamSendersFromHistory() {
        spamSenders.clear();
        ArrayList<Object[]> history = DatabaseConnection.getMessageHistory();
        for (Object[] item : history) {
            Message msg = (Message) item[0];
            if ("PRIVATE".equals(msg.getChatType()) && loggedInUser.equalsIgnoreCase(msg.getRecipient())) {
                String sender = msg.getSender();
                if (sender != null && !sender.equalsIgnoreCase(loggedInUser) && !socialNetwork.areFriends(loggedInUser, sender)) {
                    spamSenders.add(sender);
                }
            }
        }
    }

    public void onMessageReceivedFrom(String sender) {
        if (sender == null || sender.equalsIgnoreCase(loggedInUser)) {
            return; // ممنوع تحط نفسك في السبام
        }
        socialNetwork.loadFromDatabase(loggedInUser);
        if (!socialNetwork.areFriends(loggedInUser, sender)) {
            spamSenders.add(sender);
        } else {
            spamSenders.remove(sender);
        }
        javafx.application.Platform.runLater(this::renderCurrentView);
    }

    private void renderCurrentView() {
        accountsList.getChildren().clear();
        String query = searchField.getText().trim().toLowerCase();
        user me = socialNetwork.getCurrentUser();
        if (me == null) return;

        if (!query.isEmpty()) {
            addSectionHeader("Search Results");
            for (String uname : DatabaseConnection.getAllUsersFromDB()) {
                if (uname.equalsIgnoreCase(loggedInUser)) continue;
                if (uname.toLowerCase().contains(query)) {
                    accountsList.getChildren().add(createSearchUserRow(uname));
                }
            }
            return;
        }

        if (!showingFriendsTab) {
            // 1. زرار Spam فوق Friends Chats
            Button btnSpamHeader = new Button(
                (showingSpamList ? "▼ " : "▶ ") + "Spam (" + spamSenders.size() + ")"
            );
            btnSpamHeader.setMaxWidth(Double.MAX_VALUE);
            btnSpamHeader.setAlignment(Pos.CENTER_LEFT);
            btnSpamHeader.setPadding(new Insets(10, 12, 10, 12));
            btnSpamHeader.setStyle(
                "-fx-background-color: #FFF3E0; -fx-text-fill: #E65100; -fx-font-weight: bold; "
                + "-fx-cursor: hand; -fx-border-color: #FFE0B2; -fx-border-width: 0 0 1 0;"
            );
            btnSpamHeader.setOnAction(e -> {
                showingSpamList = !showingSpamList;
                renderCurrentView();
            });
            accountsList.getChildren().add(btnSpamHeader);

            // عرض شاتات السبام فقط لما تضغطي على الزرار
            if (showingSpamList) {
                if (spamSenders.isEmpty()) {
                    Label empty = new Label("No spam messages");
                    empty.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
                    empty.setPadding(new Insets(8, 20, 8, 20));
                    accountsList.getChildren().add(empty);
                } else {
                    for (String s : spamSenders) {
                        accountsList.getChildren().add(createChatRow(s));
                    }
                }
            }

            // 2. بعدها Friends Chats
            addSectionHeader("Friends Chats");
            for (user f : me.getFriends()) {
                accountsList.getChildren().add(createChatRow(f.getUsername()));
            }
        } else {
            addSectionHeader("Friend Requests (" + me.getIncomingRequests().size() + ")");
            for (user u : me.getIncomingRequests()) {
                accountsList.getChildren().add(createActionRow(u.getUsername(), "Accept", "Reject",
                    () -> { socialNetwork.acceptFriendRequest(me, u); spamSenders.remove(u.getUsername()); renderCurrentView(); },
                    () -> { socialNetwork.rejectFriendRequest(me, u); renderCurrentView(); }));
            }

            addSectionHeader("Friends (" + me.getFriends().size() + ")");
            for (user u : me.getFriends()) {
                accountsList.getChildren().add(createActionRow(u.getUsername(), "Chat", "Remove",
                    () -> openChatWith(u.getUsername()),
                    () -> { socialNetwork.removeFriend(me, u); renderCurrentView(); }));
            }

            addSectionHeader("Pending (" + me.getPendingRequests().size() + ")");
            for (user u : me.getPendingRequests()) {
                accountsList.getChildren().add(createSingleActionRow(u.getUsername(), "Cancel",
                    () -> { socialNetwork.cancelFriendRequest(me, u); renderCurrentView(); }));
            }

            List<user> suggestions = socialNetwork.getPeopleYouMayKnow(me);
            addSectionHeader("People You May Know (" + suggestions.size() + ")");
            for (user u : suggestions) {
                accountsList.getChildren().add(createSingleActionRow(u.getUsername(), "Add Friend",
                    () -> { socialNetwork.sendFriendRequest(me, u); renderCurrentView(); }));
            }
        }
    }

    // هنا أي يوزر في البحث تقدرِ تفتحي معاه Chat حتى لو مش صديقك
    private HBox createSearchUserRow(String targetUsername) {
        user me = socialNetwork.getCurrentUser();
        user other = socialNetwork.getUserByUsername(targetUsername);
        if (other == null) {
            socialNetwork.loadFromDatabase(loggedInUser);
            other = socialNetwork.getUserByUsername(targetUsername);
        }
        final user target = other;
        if (me == null || target == null) return new HBox(new Label(targetUsername));

        if (me.getOutEdges().contains(target) && me.getInEdges().contains(target)) {
            return createActionRow(targetUsername, "Chat", "Remove",
                () -> openChatWith(targetUsername),
                () -> { socialNetwork.removeFriend(me, target); renderCurrentView(); });
        } else if (me.getOutEdges().contains(target)) {
            return createActionRow(targetUsername, "Chat", "Cancel",
                () -> openChatWith(targetUsername),
                () -> { socialNetwork.cancelFriendRequest(me, target); renderCurrentView(); });
        } else if (me.getInEdges().contains(target)) {
            return createThreeActionRow(targetUsername, "Chat", "Accept", "Reject",
                () -> openChatWith(targetUsername),
                () -> { socialNetwork.acceptFriendRequest(me, target); spamSenders.remove(targetUsername); renderCurrentView(); },
                () -> { socialNetwork.rejectFriendRequest(me, target); renderCurrentView(); });
        } else {
            return createActionRow(targetUsername, "Chat", "Add Friend",
                () -> openChatWith(targetUsername),
                () -> { socialNetwork.sendFriendRequest(me, target); renderCurrentView(); });
        }
    }

    private void openChatWith(String username) {
        if (chatArea != null) chatArea.switchChat(username, Color.GRAY);
        if (app.getClient() != null) {
            app.getClient().setCurrentChatType("PRIVATE");
            app.getClient().setCurrentRecipient(username);
        }
        unreadCounters.put(username, 0);
        StackPane container = badgeContainers.get(username);
        if (container != null) container.setVisible(false);
    }

    public void incrementUnreadCount(String contactName) {
        if (contactName == null || contactName.equalsIgnoreCase(loggedInUser)) return;
        int count = unreadCounters.getOrDefault(contactName, 0) + 1;
        unreadCounters.put(contactName, count);
        javafx.application.Platform.runLater(() -> {
            Label label = badgeLabels.get(contactName);
            StackPane container = badgeContainers.get(contactName);
            if (label != null && container != null) {
                label.setText(String.valueOf(count));
                container.setVisible(true);
            }
        });
    }

    private void addSectionHeader(String title) {
        Label lbl = new Label(title);
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #555; -fx-font-size: 12px;");
        lbl.setPadding(new Insets(10, 10, 4, 10));
        accountsList.getChildren().add(lbl);
    }

    private HBox createChatRow(String name) {
        HBox left = new HBox(12, new Circle(18, Color.GRAY), new Label(name));
        left.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(left, Priority.ALWAYS);

        StackPane badgeContainer = new StackPane();
        int count = unreadCounters.getOrDefault(name, 0);
        badgeContainer.setVisible(count > 0);
        Circle badgeCircle = new Circle(10, Color.RED);
        Label badgeLabel = new Label(String.valueOf(count));
        badgeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;");
        badgeContainer.getChildren().addAll(badgeCircle, badgeLabel);

        badgeLabels.put(name, badgeLabel);
        badgeContainers.put(name, badgeContainer);

        HBox row = new HBox(left, badgeContainer);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle("-fx-background-color: white; -fx-cursor: hand;");
        row.setOnMouseClicked(e -> openChatWith(name));
        return row;
    }

    private HBox createSingleActionRow(String name, String btnText, Runnable action) {
        Label lbl = new Label(name);
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Button btn = new Button(btnText);
        btn.setOnAction(e -> action.run());
        HBox row = new HBox(10, new Circle(14, Color.LIGHTBLUE), lbl, btn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));
        row.setStyle("-fx-background-color: white;");
        return row;
    }

    private HBox createActionRow(String name, String btn1Text, String btn2Text, Runnable a1, Runnable a2) {
        Label lbl = new Label(name);
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Button btn1 = new Button(btn1Text);
        Button btn2 = new Button(btn2Text);
        btn1.setOnAction(e -> a1.run());
        btn2.setOnAction(e -> a2.run());
        HBox row = new HBox(6, new Circle(14, Color.LIGHTBLUE), lbl, btn1, btn2);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));
        row.setStyle("-fx-background-color: white;");
        return row;
    }

    private HBox createThreeActionRow(String name, String b1, String b2, String b3, Runnable a1, Runnable a2, Runnable a3) {
        Label lbl = new Label(name);
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Button btn1 = new Button(b1);
        Button btn2 = new Button(b2);
        Button btn3 = new Button(b3);
        btn1.setOnAction(e -> a1.run());
        btn2.setOnAction(e -> a2.run());
        btn3.setOnAction(e -> a3.run());
        HBox row = new HBox(4, new Circle(14, Color.LIGHTBLUE), lbl, btn1, btn2, btn3);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 10, 8, 10));
        row.setStyle("-fx-background-color: white;");
        return row;
    }

    public VBox getRoot() { return leftSide; }
}