package com.example.app.chat;

public class SubChannel {
    private final long id;
    private final String name;

    public SubChannel(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() { return id; }
    public String getName() { return name; }
}
