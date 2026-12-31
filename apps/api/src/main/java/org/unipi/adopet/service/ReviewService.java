package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.response.ApplicationReviewResponse;
import org.unipi.adopet.dto.response.ReviewQueueItemResponse;
import org.unipi.adopet.security.AuthenticatedUser;

public interface ReviewService {

    List<ReviewQueueItemResponse> queue(AuthenticatedUser staff);

    ApplicationReviewResponse open(AuthenticatedUser staff, String applicationId);

    void release(AuthenticatedUser staff, String applicationId);

    void approve(AuthenticatedUser staff, String applicationId, String note);

    void reject(AuthenticatedUser staff, String applicationId, String note);

}
