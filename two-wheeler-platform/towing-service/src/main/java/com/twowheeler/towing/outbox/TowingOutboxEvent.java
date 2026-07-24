package com.twowheeler.towing.outbox;

import com.twowheeler.common.outbox.OutboxEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "towing_outbox", schema = "towing")
@Getter @Setter @NoArgsConstructor
public class TowingOutboxEvent extends OutboxEvent {

    @Builder
    public TowingOutboxEvent(String topic, String eventType,
                              String aggregateId, String payload) {
        super(topic, eventType, aggregateId, payload);
    }
}
