package org.unipi.adopet.controller.staff;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.unipi.adopet.dto.request.AnimalRequest;
import org.unipi.adopet.dto.request.StaffAnimalFilter;
import org.unipi.adopet.dto.response.OverlookedAnimalResponse;
import org.unipi.adopet.dto.response.StaffAnimalResponse;
import org.unipi.adopet.dto.response.AnimalSummaryResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.StaffAnimalService;
import org.unipi.adopet.util.ApiPaths;
import org.unipi.adopet.dto.request.MedicalRecordRequest;
import org.unipi.adopet.dto.request.StayOutcomeRequest;
import org.unipi.adopet.dto.request.StayRequest;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.STAFF + "/animals")
@RequiredArgsConstructor
public class StaffAnimalController {

    private final StaffAnimalService staffAnimalService;

    @GetMapping
    public PageResponse<AnimalSummaryResponse> list(
            @CurrentUser AuthenticatedUser staff,
            @ParameterObject StaffAnimalFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return staffAnimalService.list(staff, filter, pageable);
    }

    @GetMapping("/{id}")
    public StaffAnimalResponse get(@CurrentUser AuthenticatedUser staff, @PathVariable String id) {
        return staffAnimalService.get(staff, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffAnimalResponse create(@CurrentUser AuthenticatedUser staff, @Valid @RequestBody AnimalRequest request) {
        return staffAnimalService.create(staff, request);
    }

    @PutMapping("/{id}")
    public StaffAnimalResponse update(@CurrentUser AuthenticatedUser staff, @PathVariable String id,
                                       @Valid @RequestBody AnimalRequest request) {
        return staffAnimalService.update(staff, id, request);
    }

    @PostMapping(path = "/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public StaffAnimalResponse addPhoto(@CurrentUser AuthenticatedUser staff, @PathVariable String id,
                                         @RequestPart("file") MultipartFile file) {
        return staffAnimalService.addPhoto(staff, id, file);
    }

    @DeleteMapping("/{id}/photos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhoto(@CurrentUser AuthenticatedUser staff, @PathVariable String id, @RequestParam String key) {
        staffAnimalService.deletePhoto(staff, id, key);
    }
    @PostMapping("/{id}/medical-records")
    public StaffAnimalResponse addMedicalRecord(@CurrentUser AuthenticatedUser staff, @PathVariable String id,
                                                @Valid @RequestBody MedicalRecordRequest request) {
        return staffAnimalService.addMedicalRecord(staff, id, request);
    }

    @PostMapping("/{id}/stays/close")
    public StaffAnimalResponse closeStay(@CurrentUser AuthenticatedUser staff, @PathVariable String id,
                                         @Valid @RequestBody StayOutcomeRequest request) {
        return staffAnimalService.closeStay(staff, id, request);
    }

    @PostMapping("/{id}/stays")
    public StaffAnimalResponse newIntake(@CurrentUser AuthenticatedUser staff, @PathVariable String id,
                                         @Valid @RequestBody StayRequest request) {
        return staffAnimalService.newIntake(staff, id, request);
    }
    @GetMapping("/overlooked")
    public List<OverlookedAnimalResponse> overlooked(@CurrentUser AuthenticatedUser staff,
                                                     @RequestParam(defaultValue = "10") int limit) {
        return staffAnimalService.overlooked(staff, Math.clamp(limit, 1, 50));
    }

}
