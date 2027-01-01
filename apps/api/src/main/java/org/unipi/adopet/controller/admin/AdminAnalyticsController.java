package org.unipi.adopet.controller.admin;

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
import org.unipi.adopet.service.AnalyticsService;
import org.unipi.adopet.util.ApiPaths;

/** The whole platform, or one shelter when shelterId is given. */
@RestController
@RequestMapping(ApiPaths.ADMIN + "/analytics")
@RequiredArgsConstructor
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/adoptions-per-month")
    public ReportResponse<MonthlyAdoptionsResponse> adoptionsPerMonth(
            @RequestParam(required = false) String shelterId, @RequestParam(defaultValue = "12") int months) {
        return analyticsService.adoptionsPerMonth(shelterId, Math.clamp(months, 1, 36));
    }

    @GetMapping("/length-of-stay")
    public ReportResponse<LengthOfStayResponse> lengthOfStay(@RequestParam(required = false) String shelterId) {
        return analyticsService.lengthOfStay(shelterId);
    }

    @GetMapping("/outcomes")
    public ReportResponse<OutcomeCountResponse> outcomes(@RequestParam(required = false) String shelterId) {
        return analyticsService.outcomes(shelterId);
    }

    /** Without shelterId: one row per shelter, best approval rate first. */
    @GetMapping("/approval-rate")
    public ReportResponse<ApprovalRateResponse> approvalRate(@RequestParam(required = false) String shelterId) {
        return analyticsService.approvalRates(shelterId);
    }
}
