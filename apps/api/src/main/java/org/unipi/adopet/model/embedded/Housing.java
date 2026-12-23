package org.unipi.adopet.model.embedded;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.unipi.adopet.model.enums.HousingType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Housing {
    private HousingType type;
    private int areasqm;
    private boolean hasGarden;
    private boolean isRented;
}
