package training.day04.spring;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Scan the exercise and shared fixtures only; references are opt-in through tests. */
@SpringBootApplication(scanBasePackages = {
        "training.day04.spring.exercise", "training.day04.spring.shared"})
public class Day04Application {
}
