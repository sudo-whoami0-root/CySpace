package com.example.app.chat;

public class ChatMessage {
    private long id;
    private String senderUsername;
    private String senderDisplayName;
    private String content;
    private String timestamp; // ISO-8601
    private boolean isOwn;   // set client-side

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String senderUsername) { this.senderUsername = senderUsername; }

    public String getSenderDisplayName() { return senderDisplayName; }
    public void setSenderDisplayName(String senderDisplayName) { this.senderDisplayName = senderDisplayName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public boolean isOwn() { return isOwn; }
    public void setOwn(boolean own) { isOwn = own; }
}
