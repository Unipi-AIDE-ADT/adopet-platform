package org.unipi.adopet.controller.staff;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.DashboardResponse;
import org.unipi.adopet.dto.response.IncompleteListingResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.DashboardService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.STAFF + "/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse dashboard(@CurrentUser AuthenticatedUser staff) {
        return dashboardService.dashboard(staff);
    }

    @GetMapping("/incomplete-listings")
    public List<IncompleteListingResponse> incompleteListings(@CurrentUser AuthenticatedUser staff,
                                                              @RequestParam(defaultValue = "6") int limit) {
        return dashboardService.incompleteListings(staff, Math.clamp(limit, 1, 50));
    }
}
