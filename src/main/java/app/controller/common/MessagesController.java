package app.controller.common;

import app.enums.ReservationStatus;
import app.enums.UserRole;
import app.model.Company;
import app.model.Message;
import app.model.Reservation;
import app.model.User;
import app.repository.CompanyRepository;
import app.repository.MessageRepository;
import app.repository.ReservationRepository;
import app.repository.UserRepository;
import app.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class MessagesController {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int PREVIEW_LENGTH = 40;

    private static final String STATUS_NOT_COMPLETED = "Not completed";
    private static final String STATUS_COMPLETED = "Completed";
    private static final String STATUS_ALL = "All";

    @FXML private ListView<Conversation> conversationsList;
    @FXML private ListView<Message> messagesList;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TextArea newMessageArea;
    @FXML private Button sendButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Label conversationTitleLabel;
    @FXML private Label noConversationsLabel;

    private final MessageRepository messageRepository = new MessageRepository();
    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final UserRepository userRepository = new UserRepository();
    private final CompanyRepository companyRepository = new CompanyRepository();

    private final ObservableList<Conversation> conversations = FXCollections.observableArrayList();
    private final FilteredList<Conversation> visibleConversations =
            new FilteredList<>(conversations, conversation -> true);

    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = Session.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        conversationsList.setItems(visibleConversations);
        conversationsList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Conversation conversation, boolean empty) {
                super.updateItem(conversation, empty);
                if (empty || conversation == null) {
                    setText(null);
                } else {
                    setText(conversation.getDisplayName());
                }
            }
        });

        messagesList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Message message, boolean empty) {
                super.updateItem(message, empty);
                if (empty || message == null) {
                    setText(null);
                } else {
                    String senderName = isMe(message.getSender())
                            ? "You" : message.getSender().getFullName();
                    String text = "[" + DATE_TIME_FORMAT.format(message.getSentAt()) + "] "
                            + senderName + ": " + message.getContent();
                    if (message.getEditedAt() != null) {
                        text += " (edited)";
                    }
                    setText(text);
                }
            }
        });

        searchField.textProperty().addListener((observable, old, query) ->
                visibleConversations.setPredicate(conversation -> matchesQuery(conversation, query)));

        statusFilter.setItems(FXCollections.observableArrayList(
                STATUS_NOT_COMPLETED, STATUS_COMPLETED, STATUS_ALL));
        statusFilter.setValue(STATUS_NOT_COMPLETED);
        statusFilter.valueProperty().addListener((observable, old, status) -> refreshKeepingSelection());

        conversationsList.getSelectionModel().selectedItemProperty().addListener(
                (observable, old, selected) -> showConversation(selected));
        messagesList.getSelectionModel().selectedItemProperty().addListener(
                (observable, old, selected) -> refreshMessageActionButtons());

        refresh();
    }

    private void refresh() {
        List<Reservation> allReservations = loadReservations();
        List<Reservation> reservations = allReservations.stream()
                .filter(this::matchesStatusFilter)
                .toList();
        List<Message> myMessages = messageRepository.findByParticipantWithDetails(currentUser).stream()
                .filter(message -> matchesStatusFilter(message.getReservation())
                        || isUnreadForMe(message))
                .toList();
        conversations.setAll(buildConversations(reservations, myMessages));

        boolean hasConversations = !conversations.isEmpty();
        conversationsList.setVisible(hasConversations);
        conversationsList.setManaged(hasConversations);
        noConversationsLabel.setVisible(!hasConversations);
        noConversationsLabel.setManaged(!hasConversations);
        noConversationsLabel.setText(allReservations.isEmpty()
                ? "No one to message yet"
                : "No conversations for the selected filter");

        Conversation selected = conversationsList.getSelectionModel().getSelectedItem();
        if (selected != null && conversations.contains(selected)) {
            showConversation(selected);
        } else {
            showConversation(null);
        }
    }

    private void refreshKeepingSelection() {
        Conversation selected = conversationsList.getSelectionModel().getSelectedItem();
        refresh();
        if (selected == null) {
            return;
        }
        for (Conversation conversation : conversations) {
            if (conversation.hasSameParticipantsAs(selected)) {
                conversationsList.getSelectionModel().select(conversation);
                break;
            }
        }
    }

    private List<Reservation> loadReservations() {
        if (currentUser.getRole() == UserRole.PET_OWNER) {
            return reservationRepository.findByCustomerWithDetails(currentUser);
        }
        if (currentUser.getRole() == UserRole.CARETAKER) {
            return reservationRepository.findByCaretakerWithDetails(currentUser);
        }
        if (currentUser.getRole() == UserRole.COMPANY_MANAGER) {
            Company company = companyRepository.findByManager(currentUser);
            return company == null
                    ? List.of()
                    : reservationRepository.findByCompanyWithDetails(company);
        }
        return List.of();
    }

    private List<Conversation> buildConversations(List<Reservation> reservations, List<Message> myMessages) {
        Map<String, Conversation> byKey = new TreeMap<>();
        for (Reservation reservation : reservations) {
            for (User participant : collectParticipants(reservation)) {
                byKey.computeIfAbsent(conversationKey(reservation, participant),
                        key -> new Conversation(reservation, participant));
            }
        }
        for (Message message : myMessages) {
            User other = isMe(message.getSender()) ? message.getReceiver() : message.getSender();
            byKey.computeIfAbsent(conversationKey(message.getReservation(), other),
                    key -> new Conversation(message.getReservation(), other))
                    .add(message);
        }
        List<Conversation> result = new ArrayList<>(byKey.values());
        // Conversations with unread messages always sort to the top, so they stay
        // visible even when their reservation is filtered out by status.
        result.sort(Comparator.comparing(Conversation::isUnread, Comparator.reverseOrder())
                .thenComparing(Conversation::getLastActivity,
                        Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    private List<User> collectParticipants(Reservation reservation) {
        Map<Integer, User> participants = new TreeMap<>();
        addParticipant(participants, reservation.getCustomer());
        addParticipant(participants, reservation.getCaretaker());
        addParticipant(participants, reservation.getServiceTimeSlot().getService()
                .getCompany().getManager());
        return List.copyOf(participants.values());
    }

    private void addParticipant(Map<Integer, User> participants, User user) {
        if (user != null && !isMe(user)) {
            participants.putIfAbsent(user.getId(), user);
        }
    }

    private String conversationKey(Reservation reservation, User other) {
        return reservation.getId() + ":" + other.getId();
    }

    private boolean matchesStatusFilter(Reservation reservation) {
        String status = statusFilter.getValue();
        if (STATUS_ALL.equals(status)) {
            return true;
        }
        boolean completed = reservation.getStatus() == ReservationStatus.COMPLETED;
        return STATUS_COMPLETED.equals(status) == completed;
    }

    private boolean matchesQuery(Conversation conversation, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String text = (conversation.getOther().getFullName() + " "
                + conversation.getOther().getUsername() + " "
                + "#" + conversation.getReservation().getId() + " "
                + conversation.getReservation().getServiceTimeSlot().getService().getName())
                .toLowerCase(Locale.ROOT);
        return text.contains(query.trim().toLowerCase(Locale.ROOT));
    }

    private void showConversation(Conversation selected) {
        messagesList.getItems().clear();
        editButton.setDisable(true);
        deleteButton.setDisable(true);
        sendButton.setDisable(selected == null);

        if (selected == null) {
            conversationTitleLabel.setText(conversations.isEmpty()
                    ? noConversationsLabel.getText()
                    : "Select a conversation");
            return;
        }

        conversationTitleLabel.setText("Chat with " + selected.getOther().getFullName()
                + " (" + selected.getOther().getRole() + ") — reservation #"
                + selected.getReservation().getId() + ", "
                + selected.getReservation().getServiceTimeSlot().getService().getName());

        markIncomingAsRead(selected);
        messagesList.getItems().setAll(selected.getMessages());
        conversationsList.refresh();
    }

    private void markIncomingAsRead(Conversation conversation) {
        boolean anyMarked = false;
        for (Message message : conversation.getMessages()) {
            if (isMe(message.getReceiver()) && message.getReadAt() == null) {
                message.markAsRead();
                messageRepository.update(message);
                anyMarked = true;
            }
        }
        if (anyMarked) {
            conversation.refreshUnreadCount(currentUser);
        }
    }

    private void refreshMessageActionButtons() {
        Message selected = messagesList.getSelectionModel().getSelectedItem();
        boolean ownMessage = selected != null && isMe(selected.getSender());
        editButton.setDisable(!ownMessage);
        deleteButton.setDisable(!ownMessage);
    }

    @FXML
    protected void onSendClick() {
        Conversation conversation = conversationsList.getSelectionModel().getSelectedItem();
        if (conversation == null) {
            return;
        }
        String content = newMessageArea.getText() == null ? "" : newMessageArea.getText().trim();
        if (content.isEmpty()) {
            showError("Message cannot be empty.");
            return;
        }
        try {
            User sender = userRepository.findByIdWithMessages(currentUser.getId());
            User receiver = userRepository.findByIdWithMessages(conversation.getOther().getId());
            Reservation reservation =
                    reservationRepository.findByIdWithMessages(conversation.getReservation().getId());
            Message message = new Message(content, sender, receiver, reservation);
            messageRepository.save(message);

            newMessageArea.clear();
            refreshKeepingSelection();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    protected void onEditClick() {
        Message selected = messagesList.getSelectionModel().getSelectedItem();
        if (selected == null || !isMe(selected.getSender())) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getContent());
        dialog.setHeaderText("Edit your message");
        dialog.setContentText("Message:");
        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }
        try {
            selected.editContent(result.get().trim());
            messageRepository.update(selected);
            refreshKeepingSelection();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    protected void onDeleteClick() {
        Message selected = messagesList.getSelectionModel().getSelectedItem();
        if (selected == null || !isMe(selected.getSender())) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete this message? This cannot be undone.", ButtonType.OK, ButtonType.CANCEL);
        confirmation.setHeaderText("Delete message");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            messageRepository.delete(selected);
            refreshKeepingSelection();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private boolean isUnreadForMe(Message message) {
        return isMe(message.getReceiver()) && message.getReadAt() == null;
    }

    private boolean isMe(User user) {
        return user != null && user.getId() == currentUser.getId();
    }

    private void showError(String message) {
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setHeaderText("Message was not saved");
        error.setContentText(message);
        error.showAndWait();
    }

    private final class Conversation {

        private final Reservation reservation;
        private final User other;
        private final List<Message> messages = new ArrayList<>();
        private int unreadCount;

        private Conversation(Reservation reservation, User other) {
            this.reservation = reservation;
            this.other = other;
            this.unreadCount = 0;
        }

        private void add(Message message) {
            messages.add(message);
            if (isMe(message.getReceiver()) && message.getReadAt() == null) {
                unreadCount++;
            }
        }

        private void refreshUnreadCount(User user) {
            unreadCount = (int) messages.stream()
                    .filter(message -> message.getReceiver().getId() == user.getId()
                            && message.getReadAt() == null)
                    .count();
        }

        private Reservation getReservation() {
            return reservation;
        }

        private User getOther() {
            return other;
        }

        private List<Message> getMessages() {
            return messages;
        }

        private LocalDateTime getLastActivity() {
            return messages.isEmpty() ? null : messages.get(messages.size() - 1).getSentAt();
        }

        private boolean isUnread() {
            return unreadCount > 0;
        }

        private boolean hasSameParticipantsAs(Conversation otherConversation) {
            return reservation.getId() == otherConversation.reservation.getId()
                    && other.getId() == otherConversation.other.getId();
        }

        private String getDisplayName() {
            String header = other.getFullName() + " (" + other.getRole() + ") — #"
                    + reservation.getId() + " "
                    + reservation.getServiceTimeSlot().getService().getName();
            String preview;
            if (messages.isEmpty()) {
                preview = "No messages yet";
            } else {
                Message last = messages.get(messages.size() - 1);
                String author = isMe(last.getSender()) ? "You" : last.getSender().getFullName();
                preview = DATE_TIME_FORMAT.format(last.getSentAt()) + " " + author + ": "
                        + shorten(last.getContent());
            }
            if (unreadCount > 0) {
                preview += "  [" + unreadCount + " unread]";
            }
            return header + "\n" + preview;
        }

        private String shorten(String content) {
            String singleLine = content.replace("\n", " ");
            return singleLine.length() <= PREVIEW_LENGTH
                    ? singleLine
                    : singleLine.substring(0, PREVIEW_LENGTH) + "...";
        }
    }
}
