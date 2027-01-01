package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.unipi.adopet.dto.request.AnimalRequest;
import org.unipi.adopet.dto.request.StaffAnimalFilter;
import org.unipi.adopet.dto.response.StaffAnimalResponse;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.mapper.AnimalMapper;
import org.unipi.adopet.model.Animal;
import org.unipi.adopet.model.Shelter;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.embedded.Stay;
import org.unipi.adopet.model.enums.AnimalStatus;
import org.unipi.adopet.repository.BreedCatalog;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.repository.mongodb.ShelterRepository;
import org.unipi.adopet.repository.redis.AnimalCache;
import org.unipi.adopet.repository.redis.DashboardCache;
import org.unipi.adopet.repository.redis.SearchCache;
import org.unipi.adopet.repository.storage.PhotoStorage;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.StaffAnimalService;
import org.unipi.adopet.service.exception.BadRequestException;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.sync.GraphOutboxWriter;
import org.unipi.adopet.util.AfterCommit;
import java.time.ZoneOffset;

import org.unipi.adopet.dto.request.MedicalRecordRequest;
import org.unipi.adopet.dto.request.StayOutcomeRequest;
import org.unipi.adopet.dto.request.StayRequest;
import org.unipi.adopet.model.embedded.MedicalRecord;
import org.unipi.adopet.model.enums.ApplicationStatus;
import org.unipi.adopet.service.exception.ConflictException;
import java.time.Duration;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.unipi.adopet.dto.response.OverlookedAnimalResponse;
import org.unipi.adopet.dto.response.RecommendationResponse;
import org.unipi.adopet.repository.neo4j.AnimalNodeRepository;


@Slf4j
@Service
@RequiredArgsConstructor
public class StaffAnimalServiceImpl implements StaffAnimalService {

    private final AnimalRepository animalRepository;
    private final ShelterRepository shelterRepository;
    private final ShelterAccess shelterAccess;
    private final BreedCatalog breedCatalog;
    private final AnimalMapper animalMapper;
    private final PhotoStorage photoStorage;
    private final GraphOutboxWriter graphOutboxWriter;
    private final AnimalCache animalCache;
    private final SearchCache searchCache;
    private final DashboardCache dashboardCache;
    private final ApplicationRepository applicationRepository;
    private final AnimalNodeRepository animalNodeRepository;

    @Override
    public PageResponse<AnimalSummaryResponse> list(AuthenticatedUser staff, StaffAnimalFilter filter, Pageable pageable) {
        return PageResponse.from(animalRepository.findInShelter(staff.shelterId(), filter, pageable)
                .map(animalMapper::toSummary));
    }

    @Override
    public StaffAnimalResponse get(AuthenticatedUser staff, String animalId) {
        return animalMapper.toStaff(shelterAccess.loadOwnAnimal(animalId, staff));
    }

    @Override
    @Transactional
    public StaffAnimalResponse create(AuthenticatedUser staff, AnimalRequest request) {
        checkBreed(request);
        Shelter shelter = shelterRepository.findById(staff.shelterId())
                .orElseThrow(() -> new NotFoundException("Shelter " + staff.shelterId() + " not found"));
        Instant now = Instant.now();

        Animal animal = new Animal();
        animalMapper.copyInto(request, animal);
        animal.setId(new ObjectId().toHexString());
        animal.setShelter(ShelterSummary.withLocation(shelter));
        animal.setStatus(AnimalStatus.AVAILABLE);
        animal.setStays(new ArrayList<>(List.of(Stay.builder()
                .intakeDate(now)
                .intakeType(request.intakeType())
                .intakeCondition(request.intakeCondition())
                .foundLocation(request.foundLocation())
                .build())));
        animal.setUpdatedAt(now);

        Animal saved = animalRepository.insert(animal);
        graphOutboxWriter.animalUpserted(saved);
        String shelterId = staff.shelterId();
        AfterCommit.run(() -> {
            log.info("Animal {} added to shelter {} by user {}", saved.getId(), shelterId, staff.id());
            searchCache.invalidateAll();
            dashboardCache.evict(shelterId);
        });
        return animalMapper.toStaff(saved);
    }

    @Override
    @Transactional
    public StaffAnimalResponse update(AuthenticatedUser staff, String animalId, AnimalRequest request) {
        if (request.version() == null) {
            throw new BadRequestException("version is required when editing an animal");
        }
        checkBreed(request);
        Animal animal = shelterAccess.loadOwnAnimal(animalId, staff);
        animalMapper.copyInto(request, animal);
        animal.setVersion(request.version());          // the version the form was loaded with
        animal.setUpdatedAt(Instant.now());
        Animal saved = animalRepository.save(animal);  // fails with 409 if someone saved in between

        graphOutboxWriter.animalUpserted(saved);
        String shelterId = staff.shelterId();
        AfterCommit.run(() -> {
            log.info("Animal {} edited by user {}, now version {}", animalId, staff.id(), saved.getVersion());
            animalCache.evict(animalId);
            searchCache.invalidateAll();
            dashboardCache.evict(shelterId);
        });
        return animalMapper.toStaff(saved);
    }

    @Override
    public StaffAnimalResponse addPhoto(AuthenticatedUser staff, String animalId, MultipartFile file) {
        shelterAccess.loadOwnAnimal(animalId, staff);
        String key = photoStorage.upload(staff.shelterId(), animalId, file);
        animalRepository.addPhoto(animalId, key, Instant.now());
        log.info("Photo added to animal {} by user {}", animalId, staff.id());
        animalCache.evict(animalId);
        searchCache.invalidateAll();
        dashboardCache.evict(staff.shelterId());
        return get(staff, animalId);
    }

    @Override
    public void deletePhoto(AuthenticatedUser staff, String animalId, String key) {
        Animal animal = shelterAccess.loadOwnAnimal(animalId, staff);
        if (!animal.getPhotos().contains(key)) {
            throw new NotFoundException("Photo not found");
        }
        animalRepository.removePhoto(animalId, key, Instant.now());
        photoStorage.delete(key);
        log.info("Photo deleted from animal {} by user {}", animalId, staff.id());
        animalCache.evict(animalId);
        searchCache.invalidateAll();
        dashboardCache.evict(staff.shelterId());
    }
    @Override
    public StaffAnimalResponse addMedicalRecord(AuthenticatedUser staff, String animalId, MedicalRecordRequest request) {
        shelterAccess.loadOwnAnimal(animalId, staff);
        MedicalRecord record = MedicalRecord.builder()
                .type(request.type())
                .date(request.date().atStartOfDay(ZoneOffset.UTC).toInstant())
                .note(request.note())
                .build();
        animalRepository.addMedicalRecord(animalId, record, Instant.now());
        animalCache.evict(animalId);
        return get(staff, animalId);
    }

    @Override
    @Transactional
    public StaffAnimalResponse closeStay(AuthenticatedUser staff, String animalId, StayOutcomeRequest request) {
        if ("Adoption".equalsIgnoreCase(request.outcomeType())) {
            throw new BadRequestException("Adoptions are recorded by approving an application");
        }
        shelterAccess.loadOwnAnimal(animalId, staff);
        if (applicationRepository.existsByAnimalIdAndStatus(animalId, ApplicationStatus.PENDING)) {
            throw new ConflictException("Decide the pending applications for this animal first");
        }
        if (!animalRepository.closeStay(animalId, request.outcomeType(), request.outcomeSubtype(), Instant.now())) {
            throw new ConflictException("This animal has no open stay");
        }

        graphOutboxWriter.animalStatusChanged(animalId, AnimalStatus.CLOSED);
        evictAnimal(animalId, staff.shelterId());
        return get(staff, animalId);
    }

    @Override
    @Transactional
    public StaffAnimalResponse newIntake(AuthenticatedUser staff, String animalId, StayRequest request) {
        shelterAccess.loadOwnAnimal(animalId, staff);
        Instant now = Instant.now();
        Stay stay = Stay.builder()
                .intakeDate(now)
                .intakeType(request.intakeType())
                .intakeCondition(request.intakeCondition())
                .foundLocation(request.foundLocation())
                .build();
        if (!animalRepository.openStay(animalId, stay, now)) {
            throw new ConflictException("This animal is already in the shelter");
        }

        graphOutboxWriter.animalStatusChanged(animalId, AnimalStatus.AVAILABLE);
        evictAnimal(animalId, staff.shelterId());
        return get(staff, animalId);
    }
    @Override
    public List<OverlookedAnimalResponse> overlooked(AuthenticatedUser staff, int limit) {
        List<String> ids = animalRepository.findAvailableIds(staff.shelterId());
        if (ids.isEmpty()) {
            return List.of();
        }

        List<RecommendationResponse> ranked;
        try {
            ranked = animalNodeRepository.overlooked(ids, limit);
        } catch (RuntimeException e) {
            log.warn("Neo4j unavailable for overlooked animals: {}", e.getMessage());
            return List.of();
        }

        Map<String, Animal> byId = animalRepository.findAllById(ranked.stream().map(RecommendationResponse::animalId).toList())
                .stream().collect(Collectors.toMap(Animal::getId, Function.identity()));
        Instant now = Instant.now();
        return ranked.stream()
                .filter(r -> byId.containsKey(r.animalId()))
                .map(r -> {
                    Animal animal = byId.get(r.animalId());
                    Long days = animal.getStays().stream()
                            .filter(s -> s.getOutcomeDate() == null && s.getIntakeDate() != null)
                            .findFirst()
                            .map(s -> Duration.between(s.getIntakeDate(), now).toDays())
                            .orElse(null);
                    return new OverlookedAnimalResponse(animalMapper.toSummary(animal), r.score(), days);
                })
                .toList();
    }


    private void evictAnimal(String animalId, String shelterId) {
        AfterCommit.run(() -> {
            animalCache.evict(animalId);
            searchCache.invalidateAll();
            dashboardCache.evict(shelterId);
        });
    }


    private void checkBreed(AnimalRequest request) {
        if (!breedCatalog.exists(request.species(), request.breed())) {
            throw new BadRequestException("Unknown breed for " + request.species() + ": " + request.breed());
        }
    }
}
