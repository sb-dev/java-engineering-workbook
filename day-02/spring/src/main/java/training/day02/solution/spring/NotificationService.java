package training.day02.solution.spring;
import training.day02.spring.MessageSender;

public final class NotificationService {
    private final MessageSender sender;

    public NotificationService(MessageSender sender) {
        this.sender = sender;
    }

    public String notify(String recipient, String message) {
        if (recipient == null || recipient.isBlank()
                || message == null || message.isBlank()) {
            throw new IllegalArgumentException("recipient and message must not be blank");
        }
        return sender.send(recipient, message);
    }
}
