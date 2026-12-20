
package com.sla;

import com.sla.model.SlaRule;
import com.sla.model.TicketPriority;
import com.sla.repository.SlaRuleRepository;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Instant;

@SpringBootApplication
@EnableScheduling
public class SlaBasedTicketAgingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SlaBasedTicketAgingApplication.class, args);
    }

    @Bean
    CommandLineRunner createDefaultSlaRules(SlaRuleRepository repository) {
        return args -> {
            createRule(repository, TicketPriority.LOW, 240, 1440);
            createRule(repository, TicketPriority.MEDIUM, 120, 720);
            createRule(repository, TicketPriority.HIGH, 30, 240);
        };
    }

    private void createRule(
            SlaRuleRepository repository,
            TicketPriority priority,
            long responseMinutes,
            long resolutionMinutes) {

        if (repository.findByPriority(priority).isEmpty()) {
            SlaRule rule = new SlaRule();
            rule.setPriority(priority);
            rule.setResponseTimeLimitMinutes(responseMinutes);
            rule.setResolutionTimeLimitMinutes(resolutionMinutes);
            rule.setUpdatedAt(Instant.now());

            repository.save(rule);
            System.out.println("Created SLA rule: " + priority);
        }
    }
}
