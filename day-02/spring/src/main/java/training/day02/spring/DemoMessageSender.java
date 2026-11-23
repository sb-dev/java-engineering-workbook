package training.day02.spring;

import org.springframework.stereotype.Component;

@Component
public final class DemoMessageSender implements MessageSender {
    @Override
    public String send(String recipient, String message) {
        return "sent:" + recipient + ":" + message;
    }
}
