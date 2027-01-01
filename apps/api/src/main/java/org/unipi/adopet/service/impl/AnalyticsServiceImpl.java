package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.unipi.adopet.dto.response.ApprovalRateResponse;
import org.unipi.adopet.dto.response.LengthOfStayResponse;
import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;
import org.unipi.adopet.dto.response.OutcomeCountResponse;
import org.unipi.adopet.dto.response.ReportResponse;
import org.unipi.adopet.repository.mongodb.AnalyticsRepository;
import org.unipi.adopet.repository.redis.AnalyticsCache;
import org.unipi.adopet.service.AnalyticsService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final AnalyticsCache analyticsCache;
    private final ObjectMapper json;

    @Override
    public ReportResponse<MonthlyAdoptionsResponse> adoptionsPerMonth(String shelterId, int months) {
        return cached(shelterId, "adoptions-per-month:" + months,
                new TypeReference<ReportResponse<MonthlyAdoptionsResponse>>() {},
                () -> analyticsRepository.adoptionsPerMonth(shelterId, monthsAgo(months)));
    }

    @Override
    public ReportResponse<LengthOfStayResponse> lengthOfStay(String shelterId) {
        return cached(shelterId, "length-of-stay",
                new TypeReference<ReportResponse<LengthOfStayResponse>>() {},
                () -> analyticsRepository.lengthOfStay(shelterId));
    }

    @Override
    public ReportResponse<OutcomeCountResponse> outcomes(String shelterId) {
        return cached(shelterId, "outcomes",
                new TypeReference<ReportResponse<OutcomeCountResponse>>() {},
                () -> analyticsRepository.outcomes(shelterId));
    }

    @Override
    public ReportResponse<ApprovalRateResponse> approvalRates(String shelterId) {
        return cached(shelterId, "approval-rate",
                new TypeReference<ReportResponse<ApprovalRateResponse>>() {},
                () -> analyticsRepository.approvalRates(shelterId));
    }

    /** Cache-aside. Redis being down only makes reports slower; it never breaks them. */
    private <T> ReportResponse<T> cached(String shelterId, String report, TypeReference<ReportResponse<T>> type,
                                         Supplier<List<T>> compute) {
        String scope = shelterId == null ? "platform" : shelterId;
        try {
            Optional<String> hit = analyticsCache.find(scope, report);
            if (hit.isPresent()) {
                return json.readValue(hit.get(), type);
            }
        } catch (RuntimeException e) {
            log.warn("Analytics cache read failed for {}:{}: {}", scope, report, e.getMessage());
        }
        ReportResponse<T> fresh = new ReportResponse<>(Instant.now(), compute.get());
        try {
            analyticsCache.save(scope, report, json.writeValueAsString(fresh));
        } catch (RuntimeException e) {
            log.warn("Analytics cache write failed for {}:{}: {}", scope, report, e.getMessage());
        }
        return fresh;
    }

    /** The first day of the month, (months - 1) months ago: 12 = this month and the 11 before it. */
    static Instant monthsAgo(int months) {
        return LocalDate.now(ZoneOffset.UTC).withDayOfMonth(1).minusMonths(months - 1L)
                .atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
