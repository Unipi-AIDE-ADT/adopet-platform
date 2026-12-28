package org.unipi.adopet.service;

import org.unipi.adopet.dto.response.MatchResponse;
import org.unipi.adopet.dto.response.PageResponse;

public interface MatchService {

    PageResponse<MatchResponse> ranked(String userId, int page, int size);
}
