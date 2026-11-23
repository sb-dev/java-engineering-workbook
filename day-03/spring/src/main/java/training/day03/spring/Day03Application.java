package training.day03.spring;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Scan exercises and shared fixtures; reference controllers are opt-in for tests. */
@SpringBootApplication(scanBasePackages = {
        "training.day03.spring.exercise", "training.day03.spring.shared"})
public class Day03Application {
}
