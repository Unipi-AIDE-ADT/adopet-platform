package org.unipi.adopet.model.embedded;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.unipi.adopet.model.enums.ExperienceLevel;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareRequirements {
    private ExperienceLevel minExperience;
    private Integer maxHoursAlone;
    private boolean okWithChildren;
    private boolean okWithOtherPets;
    private boolean needsGarden;
}
