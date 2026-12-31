package org.unipi.adopet.service;

import java.util.List;

import org.unipi.adopet.dto.response.DashboardResponse;
import org.unipi.adopet.dto.response.IncompleteListingResponse;
import org.unipi.adopet.security.AuthenticatedUser;

public interface DashboardService {

    DashboardResponse dashboard(AuthenticatedUser staff);

    /** The animals that have waited longest for an update come first. */
    List<IncompleteListingResponse> incompleteListings(AuthenticatedUser staff, int limit);
}
