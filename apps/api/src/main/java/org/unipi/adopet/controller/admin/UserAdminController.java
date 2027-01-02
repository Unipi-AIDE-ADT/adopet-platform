package org.unipi.adopet.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.request.AdopterFilter;
import org.unipi.adopet.dto.request.CreateStaffRequest;
import org.unipi.adopet.dto.request.TeamFilter;
import org.unipi.adopet.dto.request.UpdateRoleRequest;
import org.unipi.adopet.dto.response.AdopterResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.dto.response.UserResponse;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.security.CurrentUser;
import org.unipi.adopet.service.UserService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/users")
@RequiredArgsConstructor
public class UserAdminController {

    private final UserService userService;

    @GetMapping("/team")
    public PageResponse<UserResponse> team(
            @ParameterObject TeamFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return userService.team(filter, pageable);
    }

    @PostMapping("/team")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return userService.createStaff(request);
    }

    @PutMapping("/team/{id}/role")
    public UserResponse changeRole(@CurrentUser AuthenticatedUser admin, @PathVariable String id,
                                   @Valid @RequestBody UpdateRoleRequest request) {
        return userService.changeRole(admin, id, request);
    }

    @GetMapping("/adopters")
    public PageResponse<AdopterResponse> adopters(
            @ParameterObject AdopterFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return userService.adopters(filter, pageable);
    }
}
