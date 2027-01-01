package org.unipi.adopet.service;

import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;
import org.unipi.adopet.dto.response.ReportResponse;

/** shelterId null = the whole platform. Every report is cached for an hour. */
public interface AnalyticsService {

    ReportResponse<MonthlyAdoptionsResponse> adoptionsPerMonth(String shelterId, int months);

    ReportResponse<LengthOfStayResponse> lengthOfStay(String shelterId);

    ReportResponse<OutcomeCountResponse> outcomes(String shelterId);

    ReportResponse<ApprovalRateResponse> approvalRates(String shelterId);
}
