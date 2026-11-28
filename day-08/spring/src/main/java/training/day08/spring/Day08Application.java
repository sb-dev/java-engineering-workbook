package training.day08.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import training.day08.spring.common.TransferService;

@SpringBootApplication(scanBasePackages={"training.day08.spring.common","training.day08.spring.exercise"})
public class Day08Application {
    @Bean TransferService transferService() { return new TransferService(); }
    public static void main(String[] args) { SpringApplication.run(Day08Application.class,args); }
}
