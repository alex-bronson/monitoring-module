package dev.monitoring;

import dev.monitoring.agent.config.AgentProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(AgentProperties.class)
public class MonitoringApplication {

    /**
     * Выполняет main.
     */
    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");
        SpringApplication.run(MonitoringApplication.class, args);
    }
}
