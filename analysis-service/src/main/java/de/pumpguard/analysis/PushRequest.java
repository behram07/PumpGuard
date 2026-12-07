package de.pumpguard.analysis;

import org.apache.logging.log4j.message.Message;

public record PushRequest(Message message, String subscription) {
    public record Message(String data, String messageId) {

    }
}
