package org.unipi.adopet.service.impl;

import java.time.Instant;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.unipi.adopet.dto.request.AdopterFilter;
import org.unipi.adopet.dto.request.CreateStaffRequest;
import org.unipi.adopet.dto.request.TeamFilter;
import org.unipi.adopet.dto.request.UpdateRoleRequest;
import org.unipi.adopet.dto.response.AdopterResponse;
import org.unipi.adopet.dto.response.PageResponse;
import org.unipi.adopet.dto.response.UserResponse;
import org.unipi.adopet.mapper.UserMapper;
import org.unipi.adopet.model.Shelter;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.embedded.ShelterSummary;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.repository.mongodb.ShelterRepository;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.security.AuthenticatedUser;
import org.unipi.adopet.service.UserService;
import org.unipi.adopet.service.exception.BadRequestException;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.service.exception.NotFoundException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final List<Role> TEAM = List.of(Role.STAFF, Role.ADMIN);

    private final UserRepository userRepository;
    private final ShelterRepository shelterRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public PageResponse<UserResponse> team(TeamFilter filter, Pageable pageable) {
        List<Role> roles = TEAM;
        if (filter.role() != null) {
            requireTeamRole(filter.role());
            roles = List.of(filter.role());
        }
        return PageResponse.from(userRepository.searchTeam(roles, filter, pageable).map(userMapper::toResponse));
    }

    @Override
    public PageResponse<AdopterResponse> adopters(AdopterFilter filter, Pageable pageable) {
        return PageResponse.from(userRepository.searchAdopters(filter, pageable).map(userMapper::toAdopterResponse));
    }

    @Override
    public UserResponse createStaff(CreateStaffRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User staff = User.builder()
                .email(email)
                .name(request.name().trim())
                .passwordHash(passwordEncoder.encode(request.temporaryPassword()))
                .role(Role.STAFF)
                .shelter(ShelterSummary.of(loadShelter(request.shelterId())))
                .createdAt(Instant.now())
                .build();
        return userMapper.toResponse(userRepository.insert(staff));
    }

    @Override
    public UserResponse changeRole(AuthenticatedUser admin, String userId, UpdateRoleRequest request) {
        requireTeamRole(request.role());
        if (userId.equals(admin.id())) {
            throw new ConflictException("You cannot change your own role");
        }
        ShelterSummary shelter = null;                 // an admin belongs to no shelter
        if (request.role() == Role.STAFF) {
            if (!StringUtils.hasText(request.shelterId())) {
                throw new BadRequestException("shelterId is required for staff");
            }
            shelter = ShelterSummary.of(loadShelter(request.shelterId()));
        }
        return userRepository.changeRole(userId, TEAM, request.role(), shelter)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Staff or admin account not found"));
    }

    private static void requireTeamRole(Role role) {
        if (!TEAM.contains(role)) {
            throw new BadRequestException("The role must be STAFF or ADMIN");
        }
    }

    private Shelter loadShelter(String shelterId) {
        return shelterRepository.findById(shelterId)
                .orElseThrow(() -> new NotFoundException("Shelter " + shelterId + " not found"));
    }
}
