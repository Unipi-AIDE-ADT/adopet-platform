package org.unipi.adopet.model.embedded;

import java.util.HashSet;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.unipi.adopet.model.enums.Size;
import org.unipi.adopet.model.enums.Species;
import org.unipi.adopet.model.enums.Trait;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Preferences {
    @Builder.Default
    private Set<Species> species = new HashSet<>();
    @Builder.Default
    private Set<Size> sizes = new HashSet<>();
    private Integer minAgeMonths;
    private Integer maxAgeMonths;
    @Builder.Default
    private Set<Trait> traits = new HashSet<>();
}
