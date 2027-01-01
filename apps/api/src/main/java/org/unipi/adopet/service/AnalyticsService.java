package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;

/** shelterId null = the whole platform. */
public interface AnalyticsService {

    List<MonthlyAdoptionsResponse> adoptionsPerMonth(String shelterId, int months);

    List<LengthOfStayResponse> lengthOfStay(String shelterId);

    List<OutcomeCountResponse> outcomes(String shelterId);

    List<ApprovalRateResponse> approvalRates(String shelterId);


}
