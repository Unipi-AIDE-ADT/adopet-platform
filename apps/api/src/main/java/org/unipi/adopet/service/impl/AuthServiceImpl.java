package org.unipi.adopet.service.impl;

import java.time.Instant;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unipi.adopet.dto.request.RegisterRequest;
import org.unipi.adopet.dto.response.MeResponse;
import org.unipi.adopet.model.User;
import org.unipi.adopet.model.enums.Role;
import org.unipi.adopet.repository.mongodb.UserRepository;
import org.unipi.adopet.service.AuthService;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.sync.GraphOutboxWriter;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final GraphOutboxWriter graphOutboxWriter;

    @Override
    @Transactional
    public MeResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User adopter = User.builder()
                .email(email)
                .name(request.name().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.ADOPTER)
                .createdAt(Instant.now())
                .build();
        User saved = userRepository.insert(adopter);
//        graphOutboxWriter.adopterUpserted(saved.getId(), saved.getName());
        return MeResponse.of(saved);
    }
}
