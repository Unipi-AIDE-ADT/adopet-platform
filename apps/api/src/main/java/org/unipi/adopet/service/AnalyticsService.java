package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.response.MonthlyAdoptionsResponse;

/** shelterId null = the whole platform. */
public interface AnalyticsService {

    List<MonthlyAdoptionsResponse> adoptionsPerMonth(String shelterId, int months);
}
