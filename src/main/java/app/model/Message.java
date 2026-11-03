package app.model;

import java.time.LocalDateTime;

public class Message {
    private int id;
    private String content;
    private final LocalDateTime sentAt;
    private LocalDateTime readAt;
    private LocalDateTime editedAt;
    private final User sender;
    private final User receiver;

    public Message(String content, User sender, User receiver) {
        LocalDateTime now = LocalDateTime.now();
        validateMessageData(content, sender, receiver);
        this.content = content;
        this.sender = sender;
        this.receiver = receiver;
        this.sentAt = now;
        this.readAt = null;
        this.editedAt = null;
    }

    public Message(int id, String content, LocalDateTime sentAt, LocalDateTime readAt, User sender, User receiver) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer.");
        }
        validateMessageData(content, sender, receiver);
        this.id = id;
        this.content = content;
        this.sentAt = sentAt;
        this.readAt = readAt;
        this.editedAt = null;
        this.sender = sender;
        this.receiver = receiver;
    }

    private void validateMessageData(String content, User sender, User receiver) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        if (sender == null) {
            throw new IllegalArgumentException("Sender cannot be null.");
        }
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver cannot be null.");
        }
    }

    public int getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public User getSender() {
        return sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void markAsRead() {
        if (this.readAt == null) {
            this.readAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getEditedAt() {
        return editedAt;
    }

    public void editContent(String newContent) {
        if (newContent == null || newContent.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        this.content = newContent;
        this.editedAt = LocalDateTime.now();
    }

}
