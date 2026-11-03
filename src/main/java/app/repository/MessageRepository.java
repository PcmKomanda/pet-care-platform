package app.repository;

import app.model.Message;

public class MessageRepository extends JpaRepository<Message> {

    public MessageRepository() {
        super(Message.class);
    }
}
