package training.day07.spring.exercise;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Exercise: register the record and a policy bean. Profile keeps reference code separate. */
@Configuration(proxyBeanMethods = false)
@Profile("exercise")
public class ExerciseConfiguration {
    // TODO: add @EnableConfigurationProperties(ReconciliationProperties.class).
    // TODO: add @Bean ReconciliationPolicy policy(ReconciliationProperties properties).
}
