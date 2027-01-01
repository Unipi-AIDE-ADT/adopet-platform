package org.unipi.adopet.controller.staff;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;
import org.unipi.adopet.dto.response.ReportResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.AnalyticsService;
import org.unipi.adopet.util.ApiPaths;

/** The staff member's own shelter, always. */
@RestController
@RequestMapping(ApiPaths.STAFF + "/analytics")
@RequiredArgsConstructor
public class StaffAnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/adoptions-per-month")
    public ReportResponse<MonthlyAdoptionsResponse> adoptionsPerMonth(@CurrentUser AuthenticatedUser staff,
                                                                      @RequestParam(defaultValue = "12") int months) {
        return analyticsService.adoptionsPerMonth(staff.shelterId(), Math.clamp(months, 1, 36));
    }

    @GetMapping("/length-of-stay")
    public ReportResponse<LengthOfStayResponse> lengthOfStay(@CurrentUser AuthenticatedUser staff) {
        return analyticsService.lengthOfStay(staff.shelterId());
    }

    @GetMapping("/outcomes")
    public ReportResponse<OutcomeCountResponse> outcomes(@CurrentUser AuthenticatedUser staff) {
        return analyticsService.outcomes(staff.shelterId());
    }

    @GetMapping("/approval-rate")
    public ReportResponse<ApprovalRateResponse> approvalRate(@CurrentUser AuthenticatedUser staff) {
        return analyticsService.approvalRates(staff.shelterId());
    }
}
