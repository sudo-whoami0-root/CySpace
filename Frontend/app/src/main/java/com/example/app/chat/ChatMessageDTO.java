package com.example.app.chat;

public class ChatMessageDTO {
    private final String content;

    public ChatMessageDTO(String content) {
        this.content = content;
    }

    public String getContent() { return content; }
}
