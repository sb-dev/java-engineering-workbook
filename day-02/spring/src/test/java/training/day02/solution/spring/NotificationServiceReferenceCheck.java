package training.day02.solution.spring;
import training.day02.spring.MessageSender;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationServiceReferenceCheck {
    @Test
    void returnsStubbedSenderResponseAndDelegatesExactly() {
        MessageSender sender = Mockito.mock(MessageSender.class);
        Mockito.when(sender.send("samir", "hello")).thenReturn("accepted");
        NotificationService service = new NotificationService(sender);

        assertThat(service.notify("samir", "hello")).isEqualTo("accepted");
        Mockito.verify(sender).send("samir", "hello");
        Mockito.verifyNoMoreInteractions(sender);
    }

    @Test
    void preservesWhitespaceInValidMessages() {
        MessageSender sender = Mockito.mock(MessageSender.class);
        NotificationService service = new NotificationService(sender);
        service.notify(" r ", " hello ");
        Mockito.verify(sender).send(" r ", " hello ");
    }

    @Test
    void rejectsNullRecipientWithoutUsingSender() {
        MessageSender sender = Mockito.mock(MessageSender.class);
        assertThatThrownBy(() -> new NotificationService(sender).notify(null, "hello"))
                .isInstanceOf(IllegalArgumentException.class);
        Mockito.verifyNoInteractions(sender);
    }

    @Test
    void rejectsBlankRecipientWithoutUsingSender() {
        MessageSender sender = Mockito.mock(MessageSender.class);
        assertThatThrownBy(() -> new NotificationService(sender).notify(" \t", "hello"))
                .isInstanceOf(IllegalArgumentException.class);
        Mockito.verifyNoInteractions(sender);
    }

    @Test
    void rejectsNullMessageWithoutUsingSender() {
        MessageSender sender = Mockito.mock(MessageSender.class);
        assertThatThrownBy(() -> new NotificationService(sender).notify("r", null))
                .isInstanceOf(IllegalArgumentException.class);
        Mockito.verifyNoInteractions(sender);
    }

    @Test
    void rejectsBlankMessageWithoutUsingSender() {
        MessageSender sender = Mockito.mock(MessageSender.class);
        assertThatThrownBy(() -> new NotificationService(sender).notify("r", ""))
                .isInstanceOf(IllegalArgumentException.class);
        Mockito.verifyNoInteractions(sender);
    }
}
