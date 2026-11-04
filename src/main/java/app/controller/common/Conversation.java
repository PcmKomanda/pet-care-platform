package app.controller.common;

import app.model.Message;
import app.model.Reservation;
import app.model.User;
import app.util.Converters;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

class Conversation {

    private static final int PREVIEW_LENGTH = 40;

    private final Reservation reservation;
    private final User other;
    private final User me;
    private final List<Message> messages = new ArrayList<>();

    Conversation(Reservation reservation, User other, User me) {
        this.reservation = reservation;
        this.other = other;
        this.me = me;
    }

    void add(Message message) {
        messages.add(message);
    }

    Reservation getReservation() {
        return reservation;
    }

    User getOther() {
        return other;
    }

    List<Message> getMessages() {
        return messages;
    }

    LocalDateTime getLastActivity() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1).getSentAt();
    }

    int getUnreadCount() {
        return (int) messages.stream()
                .filter(message -> me.getId() == message.getReceiver().getId()
                        && message.getReadAt() == null)
                .count();
    }

    boolean isUnread() {
        return getUnreadCount() > 0;
    }

    boolean hasSameParticipantsAs(Conversation otherConversation) {
        return reservation.getId() == otherConversation.reservation.getId()
                && other.getId() == otherConversation.other.getId();
    }

    String getDisplayName() {
        String header = other.getFullName() + " (" + other.getRole() + ") — #"
                + reservation.getId() + " "
                + reservation.getServiceTimeSlot().getService().getName();
        String preview;
        if (messages.isEmpty()) {
            preview = "No messages yet";
        } else {
            Message last = messages.get(messages.size() - 1);
            String author = isMe(last.getSender()) ? "You" : last.getSender().getFullName();
            preview = Converters.DATE_TIME_FORMAT.format(last.getSentAt()) + " " + author + ": "
                    + shorten(last.getContent());
        }
        int unread = getUnreadCount();
        if (unread > 0) {
            preview += "  [" + unread + " unread]";
        }
        return header + "\n" + preview;
    }

    private boolean isMe(User user) {
        return user != null && me.getId() == user.getId();
    }

    private String shorten(String content) {
        String singleLine = content.replace("\n", " ");
        return singleLine.length() <= PREVIEW_LENGTH
                ? singleLine
                : singleLine.substring(0, PREVIEW_LENGTH) + "...";
    }
}
