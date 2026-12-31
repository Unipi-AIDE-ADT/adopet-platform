package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.unipi.adopet.dto.response.DashboardResponse;
import org.unipi.adopet.dto.response.IncompleteListingResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.model.Shelter;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.repository.mongodb.ShelterRepository;
import org.unipi.adopet.repository.redis.DashboardCache;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.DashboardService;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final AnimalRepository animalRepository;
    private final ApplicationRepository applicationRepository;
    private final ShelterRepository shelterRepository;
    private final DashboardCache dashboardCache;
    private final AnimalMapper animalMapper;

    @Override
    public List<IncompleteListingResponse> incompleteListings(AuthenticatedUser staff, int limit) {
        return animalRepository.findIncomplete(staff.shelterId(), Limit.of(limit)).stream()
                .map(animal -> new IncompleteListingResponse(
                        animalMapper.toSummary(animal),
                        animal.getPhotos() == null || animal.getPhotos().isEmpty(),
                        !StringUtils.hasLength(animal.getDescription())))
                .toList();
    }

    @Override
    public DashboardResponse dashboard(AuthenticatedUser staff) {
        String shelterId = staff.shelterId();
        Map<Object, Object> cached = dashboardCache.find(shelterId);
        if (!cached.isEmpty()) {
            return fromHash(cached);
        }
        DashboardResponse fresh = compute(shelterId);
        dashboardCache.save(shelterId, toHash(fresh));
        return fresh;
    }

    private DashboardResponse compute(String shelterId) {
        Instant monthStart = LocalDate.now(ZoneOffset.UTC).withDayOfMonth(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Document result = animalRepository.dashboardFigures(shelterId, monthStart).orElse(null);

        Map<String, Long> byStatus = new HashMap<>();
        long adoptions = 0;
        long incomplete = 0;
        Double averageStay = null;
        if (result != null) {
            for (Document row : result.getList("byStatus", Document.class)) {
                byStatus.put(row.getString("_id"), ((Number) row.get("count")).longValue());
            }
            adoptions = count(result, "adoptionsThisMonth");
            incomplete = count(result, "incompleteListings");
            List<Document> stayRows = result.getList("averageStay", Document.class);
            if (!stayRows.isEmpty() && stayRows.get(0).get("days") != null) {
                averageStay = Math.round(((Number) stayRows.get(0).get("days")).doubleValue() * 10) / 10.0;
            }
        }
        long available = byStatus.getOrDefault(AnimalStatus.AVAILABLE.name(), 0L);
        long reserved = byStatus.getOrDefault(AnimalStatus.RESERVED.name(), 0L);
        long adopted = byStatus.getOrDefault(AnimalStatus.ADOPTED.name(), 0L);
        long closed = byStatus.getOrDefault(AnimalStatus.CLOSED.name(), 0L);
        long pending = applicationRepository.countByShelterIdAndStatus(shelterId, ApplicationStatus.PENDING);
        int capacity = shelterRepository.findById(shelterId).map(Shelter::getCapacity).orElse(0);
        double occupancy = capacity == 0 ? 0 : Math.round((available + reserved) * 100.0 / capacity) / 100.0;
        return new DashboardResponse(available, reserved, adopted, closed, incomplete, pending, adoptions,
                averageStay, capacity, occupancy);
    }

    /** $count returns no row at all when it counts nothing. */
    private static long count(Document result, String part) {
        List<Document> rows = result.getList(part, Document.class);
        return rows.isEmpty() ? 0 : ((Number) rows.get(0).get("count")).longValue();
    }

    private static Map<String, String> toHash(DashboardResponse d) {
        Map<String, String> hash = new LinkedHashMap<>();
        hash.put("availableAnimals", Long.toString(d.availableAnimals()));
        hash.put("reservedAnimals", Long.toString(d.reservedAnimals()));
        hash.put("adoptedAnimals", Long.toString(d.adoptedAnimals()));
        hash.put("closedAnimals", Long.toString(d.closedAnimals()));
        hash.put("incompleteListings", Long.toString(d.incompleteListings()));
        hash.put("pendingApplications", Long.toString(d.pendingApplications()));
        hash.put("adoptionsThisMonth", Long.toString(d.adoptionsThisMonth()));
        hash.put("averageStayDays", d.averageStayDays() == null ? "" : d.averageStayDays().toString());
        hash.put("capacity", Integer.toString(d.capacity()));
        hash.put("occupancy", Double.toString(d.occupancy()));
        return hash;
    }

    private static DashboardResponse fromHash(Map<Object, Object> hash) {
        String stay = (String) hash.get("averageStayDays");
        return new DashboardResponse(
                Long.parseLong((String) hash.get("availableAnimals")),
                Long.parseLong((String) hash.get("reservedAnimals")),
                Long.parseLong((String) hash.get("adoptedAnimals")),
                Long.parseLong((String) hash.get("closedAnimals")),
                Long.parseLong((String) hash.get("incompleteListings")),
                Long.parseLong((String) hash.get("pendingApplications")),
                Long.parseLong((String) hash.get("adoptionsThisMonth")),
                stay == null || stay.isEmpty() ? null : Double.valueOf(stay),
                Integer.parseInt((String) hash.get("capacity")),
                Double.parseDouble((String) hash.get("occupancy")));
    }
}
