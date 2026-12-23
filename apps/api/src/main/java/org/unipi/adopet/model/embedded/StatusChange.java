package org.unipi.adopet.model.embedded;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.unipi.adopet.model.enums.ApplicationStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusChange {
    private ApplicationStatus status;
    private Instant at;
    @Field(targetType = FieldType.OBJECT_ID)
    private String by;
}
