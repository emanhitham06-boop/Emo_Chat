public class FileMessage extends Message {
    private final byte[] fileData;
    private final String fileName;

    public FileMessage(String sender, String chatType, String recipient, byte[] fileData, String fileName) {
        super(sender, chatType, recipient);
        this.fileData = fileData;
        this.fileName = fileName;
    }

    public byte[] getFileData() { return fileData; }
    public String getFileName() { return fileName; }
}