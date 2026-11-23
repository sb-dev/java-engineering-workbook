package training.day01.solution.spring;
import training.day01.spring.GreetingFormatter;

import org.springframework.stereotype.Service;

@Service
public final class GreetingService {
    private final GreetingFormatter formatter;

    public GreetingService(GreetingFormatter formatter) {
        this.formatter = formatter;
    }

    public String greet(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        return formatter.format(name);
    }
}
