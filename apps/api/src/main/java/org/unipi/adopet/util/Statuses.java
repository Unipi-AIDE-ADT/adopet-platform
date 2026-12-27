package org.unipi.adopet.util;

import java.util.List;

import org.unipi.adopet.model.enums.AnimalStatus;

public final class Statuses {

    /** Shown in searches and open to applications. RESERVED = someone applied, not decided yet. */
    public static final List<AnimalStatus> ADOPTABLE = List.of(AnimalStatus.AVAILABLE, AnimalStatus.RESERVED);

    private Statuses() {
    }
}
