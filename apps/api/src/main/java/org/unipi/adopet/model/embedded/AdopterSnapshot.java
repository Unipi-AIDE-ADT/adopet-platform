package org.unipi.adopet.model.embedded;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

/** The adopter as submitted with an application. Never updated. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdopterSnapshot {
    @Field(name = "_id", targetType = FieldType.OBJECT_ID)
    private String id;
    private String name;
    private AdopterProfile profile;
}
