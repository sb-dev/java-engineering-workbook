package training.day01.spring;

import org.springframework.stereotype.Component;

// Supplied collaborator. Write GreetingService yourself.
@Component
public final class GreetingFormatter {
    public String format(String name) {
        return "Hello, " + name;
    }
}
