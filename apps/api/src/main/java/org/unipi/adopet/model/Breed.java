package org.unipi.adopet.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.unipi.adopet.model.enums.Species;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Breed {
    private String name;
    private Species species;
}
