package io.github.shinyruo.hellocucumber.agent;

import java.util.List;

public interface MessagingAgent extends Agent {

    void sendMessage(String message);

    String receiveMessage();

    default void sendMessages(List<String> messages) {
        messages.forEach(this::sendMessage);
    }

    default List<String> receiveMessages() {
        return List.of(receiveMessage());
    }
}
