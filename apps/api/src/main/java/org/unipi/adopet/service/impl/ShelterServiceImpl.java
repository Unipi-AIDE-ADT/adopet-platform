package org.unipi.adopet.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.ShelterRequest;
import org.unipi.adopet.dto.response.AdminShelterResponse;
import org.unipi.adopet.dto.response.ShelterResponse;
import org.unipi.adopet.mapper.ShelterMapper;
import org.unipi.adopet.model.Shelter;
import org.unipi.adopet.repository.mongodb.AnimalRepository;
import org.unipi.adopet.repository.mongodb.ApplicationRepository;
import org.unipi.adopet.repository.mongodb.ShelterRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.repository.redis.AnimalCache;
import org.unipi.adopet.repository.redis.DashboardCache;
import org.unipi.adopet.repository.redis.SearchCache;
import org.unipi.adopet.service.ShelterService;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.util.AfterCommit;

@Service
@RequiredArgsConstructor
public class ShelterServiceImpl implements ShelterService {

    private final ShelterRepository shelterRepository;
    private final ShelterMapper shelterMapper;
    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final AnimalCache animalCache;
    private final SearchCache searchCache;
    private final DashboardCache dashboardCache;

    @Override
    public ShelterResponse get(String shelterId) {
        return shelterMapper.toResponse(load(shelterId));
    }

    @Override
    public List<AdminShelterResponse> listForAdmin() {
        Map<String, Long> inShelter = animalRepository.countInShelters();
        Map<String, List<AdminShelterResponse.StaffRef>> staff = userRepository.findShelterStaff().stream()
                .collect(Collectors.groupingBy(user -> user.getShelter().getId(), Collectors.mapping(
                        user -> new AdminShelterResponse.StaffRef(user.getId(), user.getName(), user.getEmail()),
                        Collectors.toList())));

        return shelterRepository.findAll().stream()
                .sorted(Comparator.comparing(Shelter::getName))
                .map(shelter -> {
                    long count = inShelter.getOrDefault(shelter.getId(), 0L);
                    double occupancy = shelter.getCapacity() == 0 ? 0 : Math.round(count * 100.0 / shelter.getCapacity()) / 100.0;
                    return new AdminShelterResponse(shelterMapper.toResponse(shelter), count, occupancy,
                            staff.getOrDefault(shelter.getId(), List.of()));
                })
                .toList();
    }

    @Override
    public ShelterResponse create(ShelterRequest request) {
        Shelter shelter = new Shelter();
        shelterMapper.copyInto(request, shelter);
        shelter.setId(new ObjectId().toHexString());
        return shelterMapper.toResponse(shelterRepository.insert(shelter));
    }

    @Override
    @Transactional
    public ShelterResponse update(String shelterId, ShelterRequest request) {
        Shelter shelter = load(shelterId);
        shelterMapper.copyInto(request, shelter);
        Shelter saved = shelterRepository.save(shelter);

        String name = saved.getName();
        String city = saved.getAddress().getCity();
        animalRepository.updateShelterCopies(saved);
        userRepository.updateShelterCopies(shelterId, name, city);
        applicationRepository.updateShelterCopies(shelterId, name, city);

        List<String> animalIds = animalRepository.findIdsByShelter(shelterId);
        AfterCommit.run(() -> {
            animalIds.forEach(animalCache::evict);
            searchCache.invalidateAll();
            dashboardCache.evict(shelterId);
        });
        return shelterMapper.toResponse(saved);
    }

    private Shelter load(String shelterId) {
        return shelterRepository.findById(shelterId)
                .orElseThrow(() -> new NotFoundException("Shelter " + shelterId + " not found"));
    }
}
