package org.unipi.adopet.model.embedded;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** One period in the shelter, from intake to outcome. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Stay {
    private Instant intakeDate;
    private String intakeType;
    private String intakeCondition;
    private String foundLocation;
    private Instant outcomeDate;      // null while the animal is in the shelter
    private String outcomeType;
    private String outcomeSubtype;
}
