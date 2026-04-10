package com.example.app.chat;

public class ChatMessage {
    private long chatId;
    private Sender sender;
    private String message;
    private String roomType;
    private Long roomId;
    private String timeStamp; // normalized to ISO-8601 by custom Gson deserializer
    private boolean pinned;
    private boolean isOwn; // set client-side
    private java.util.List<Reaction> reactions;

    public static class Reaction {
        private final String emoji;
        private int count;
        public Reaction(String emoji, int count) { this.emoji = emoji; this.count = count; }
        public String getEmoji() { return emoji; }
        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }
    }

    public static class Sender {
        private int id;
        private String username;
        private String firstName;
        private String lastName;
        private String email;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public long getChatId() { return chatId; }
    public void setChatId(long chatId) { this.chatId = chatId; }
    public Sender getSender() { return sender; }
    public void setSender(Sender sender) { this.sender = sender; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public String getTimeStamp() { return timeStamp; }
    public void setTimeStamp(String timeStamp) { this.timeStamp = timeStamp; }
    public boolean isPinned() { return pinned; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
    public boolean isOwn() { return isOwn; }
    public void setOwn(boolean own) { isOwn = own; }
    public java.util.List<Reaction> getReactions() {
        return reactions != null ? reactions : new java.util.ArrayList<>();
    }
    public void setReactions(java.util.List<Reaction> reactions) { this.reactions = reactions; }

    // Convenience aliases used by ChatAdapter
    public String getContent() { return message; }
    public String getTimestamp() { return timeStamp; }
    public String getSenderUsername() { return sender != null ? sender.getUsername() : ""; }
    public String getSenderDisplayName() {
        if (sender == null) return "";
        String full = ((sender.getFirstName() != null ? sender.getFirstName() : "") + " "
                + (sender.getLastName() != null ? sender.getLastName() : "")).trim();
        return full.isEmpty() ? sender.getUsername() : full;
    }
}
