package org.unipi.adopet.model;

import java.time.Instant;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.unipi.adopet.model.enums.GraphOutboxType;
import org.unipi.adopet.model.enums.OutboxStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("graph_outbox")
public class GraphOutboxEntry {

    @Id
    private String id;
    private GraphOutboxType type;
    private Map<String, Object> payload;
    private OutboxStatus status;
    private int attempts;
    private String lastError;
    private Instant createdAt;
    private Instant processedAt;
}
