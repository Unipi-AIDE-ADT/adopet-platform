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
public class AdopterProfile {
    private String city;
    private Housing housing;
    private Household household;
    private ExperienceLevel experience;
    private int hoursAwayDaily;
    private Preferences preferences;
}
