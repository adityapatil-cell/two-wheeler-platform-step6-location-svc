package com.twowheeler.workshop.outbox;

import com.twowheeler.common.outbox.OutboxEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "repair_outbox", schema = "repair")
@Getter @Setter @NoArgsConstructor
public class RepairOutboxEvent extends OutboxEvent {

    @Builder
    public RepairOutboxEvent(String topic, String eventType,
                              String aggregateId, String payload) {
        super(topic, eventType, aggregateId, payload);
    }
}
