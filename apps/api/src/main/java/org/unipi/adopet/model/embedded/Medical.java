package org.unipi.adopet.model.embedded;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Medical {
    private boolean vaccinated;
    private boolean neutered;
    @Builder.Default
    private List<MedicalRecord> records = new ArrayList<>();
}
