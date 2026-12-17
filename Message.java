import java.io.Serializable;

public abstract class Message implements Serializable {
    private final String sender;
    private final String chatType; 
    private final String recipient; 

    public Message(String sender, String chatType, String recipient) {
        this.sender = sender;
        this.chatType = chatType;
        this.recipient = recipient;
    }

    public String getSender() { return sender; }
    public String getChatType() { return chatType; }
    public String getRecipient() { return recipient; }
}