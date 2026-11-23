package training.day07.spring.solution;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import training.day07.spring.common.ReconciliationPolicy;

@Configuration(proxyBeanMethods = false)
@Profile("reference")
@EnableConfigurationProperties(ReconciliationProperties.class)
public class ReferenceConfiguration {
    @Bean
    public ReconciliationPolicy reconciliationPolicy(ReconciliationProperties properties) {
        return new ReconciliationPolicy(properties.maxAttempts(), properties.timeout());
    }
}
