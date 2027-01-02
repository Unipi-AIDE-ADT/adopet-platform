package org.unipi.adopet.service;

import org.springframework.data.domain.Pageable;
import org.unipi.adopet.dto.request.AdopterFilter;
import org.unipi.adopet.dto.request.CreateStaffRequest;
import org.unipi.adopet.dto.request.TeamFilter;
import org.unipi.adopet.dto.request.UpdateRoleRequest;
import org.unipi.adopet.dto.response.AdopterResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.dto.response.UserResponse;
import org.unipi.adopet.security.AuthenticatedUser;

public interface UserService {

    PageResponse<UserResponse> team(TeamFilter filter, Pageable pageable);

    PageResponse<AdopterResponse> adopters(AdopterFilter filter, Pageable pageable);

    UserResponse createStaff(CreateStaffRequest request);

    UserResponse changeRole(AuthenticatedUser admin, String userId, UpdateRoleRequest request);
}
