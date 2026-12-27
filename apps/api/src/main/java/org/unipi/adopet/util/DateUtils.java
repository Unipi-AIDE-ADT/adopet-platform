package org.unipi.adopet.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    private DateUtils() {
    }

    /** Age in whole months, or null when the birthdate is unknown. */
    public static Integer ageMonths(LocalDate birthDate) {
        return birthDate == null ? null : (int) ChronoUnit.MONTHS.between(birthDate, LocalDate.now());
    }
}
