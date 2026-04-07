package com.example.app.chat;

/**
 * Payload sent to /app/chat.send.
 * Backend maps this to chatMessage and fills timeStamp server-side.
 */
public class ChatMessageDTO {
    private final SenderRef sender;
    private final String message;
    private final String roomType; // "GLOBAL", "EVENT", "ORG"
    private final Long roomId;     // null for GLOBAL

    public ChatMessageDTO(int senderId, String message, String roomType, Long roomId) {
        this.sender = new SenderRef(senderId);
        this.message = message;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public SenderRef getSender() { return sender; }
    public String getMessage() { return message; }
    public String getRoomType() { return roomType; }
    public Long getRoomId() { return roomId; }

    public static class SenderRef {
        private final int id;
        SenderRef(int id) { this.id = id; }
        public int getId() { return id; }
    }
}
