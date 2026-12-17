import javafx.scene.control.*;
import javafx.scene.layout.*;

public class EmojiPicker {
    private Button btnEmoji;

    public EmojiPicker(TextField txtMessage) {
        btnEmoji = new Button("😀");
        
        
        ContextMenu emojiMenu = new ContextMenu();
        FlowPane emojiPane = new FlowPane();
        emojiPane.setHgap(5); 
        emojiPane.setVgap(5); 
        emojiPane.setPrefWrapLength(160); 
        
        String[] emojis = {"😀", "😃", "😁", "😂", "😊", "😇",
        "❤️", "💛", "💚", "💙", "💜", "🖤", "💔",
         "💯", "💢", "💥", "💫","🌟", "✨"};
        for (String em : emojis) {
            Button emBtn = new Button(em);
            emBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand;");
            
            emBtn.setOnAction(ev -> {
                txtMessage.appendText(em); 
            });
            emojiPane.getChildren().add(emBtn);
        }
        
        CustomMenuItem emojiItem = new CustomMenuItem(emojiPane);
        emojiItem.setHideOnClick(false); 
        emojiMenu.getItems().add(emojiItem);
        
        btnEmoji.setOnAction(e -> {
            emojiMenu.show(btnEmoji, javafx.geometry.Side.TOP, 0, -5); 
        });
    }

    public Button getEmojiButton() {
        return btnEmoji;
    }
}