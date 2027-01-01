package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;
import org.unipi.adopet.repository.mongodb.AnalyticsRepository;
import org.unipi.adopet.service.AnalyticsService;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AnalyticsRepository analyticsRepository;

    @Override
    public List<MonthlyAdoptionsResponse> adoptionsPerMonth(String shelterId, int months) {
        return analyticsRepository.adoptionsPerMonth(shelterId, monthsAgo(months));
    }

    @Override
    public List<LengthOfStayResponse> lengthOfStay(String shelterId) {
        return analyticsRepository.lengthOfStay(shelterId);
    }

    @Override
    public List<OutcomeCountResponse> outcomes(String shelterId) {
        return analyticsRepository.outcomes(shelterId);
    }

    @Override
    public List<ApprovalRateResponse> approvalRates(String shelterId) {
        return analyticsRepository.approvalRates(shelterId);
    }


    /** The first day of the month, (months - 1) months ago: 12 = this month and the 11 before it. */
    static Instant monthsAgo(int months) {
        return LocalDate.now(ZoneOffset.UTC).withDayOfMonth(1).minusMonths(months - 1L)
                .atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
