package org.unipi.adopet.dto.response;

/** averageStayDays is null when no stay has ended yet. occupancy is 0..1 (or above, when over capacity). */
public record DashboardResponse(
        long availableAnimals, long reservedAnimals, long adoptedAnimals, long closedAnimals,
        long incompleteListings, long pendingApplications, long adoptionsThisMonth,
        Double averageStayDays, int capacity, double occupancy) {
}
