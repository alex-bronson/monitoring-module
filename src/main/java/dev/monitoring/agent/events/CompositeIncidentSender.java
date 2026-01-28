package dev.monitoring.agent.events;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Primary
public class CompositeIncidentSender implements IncidentSender {

    private final List<IncidentSender> senders;

    public CompositeIncidentSender(List<IncidentSender> senders) {
        this.senders = senders;
    }

    /**
     * Выполняет send.
     */
    @Override
    public void send(EventEnvelope event) {
        for (IncidentSender sender : senders) {
            if (sender == this) {
                continue;
            }
            sender.send(event);
        }
    }
}
