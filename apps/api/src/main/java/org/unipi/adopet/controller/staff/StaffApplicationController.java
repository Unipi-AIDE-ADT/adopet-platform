package org.unipi.adopet.controller.staff;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.unipi.adopet.dto.response.ApplicationReviewResponse;
import org.unipi.adopet.dto.response.ReviewQueueItemResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.ReviewService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.STAFF + "/applications")
@RequiredArgsConstructor
public class StaffApplicationController {

    private final ReviewService reviewService;

    @GetMapping
    public List<ReviewQueueItemResponse> queue(@CurrentUser AuthenticatedUser staff) {
        return reviewService.queue(staff);
    }

    @GetMapping("/{id}")
    public ApplicationReviewResponse open(@CurrentUser AuthenticatedUser staff, @PathVariable String id) {
        return reviewService.open(staff, id);
    }

    @PostMapping("/{id}/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@CurrentUser AuthenticatedUser staff, @PathVariable String id) {
        reviewService.release(staff, id);
    }

}
