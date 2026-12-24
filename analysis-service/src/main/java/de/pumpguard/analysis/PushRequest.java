package de.pumpguard.analysis;

public record PushRequest(Message message, String subscription) {
    public record Message(String data, String messageId) {

    }
}
