package org.unipi.adopet.service;

import org.unipi.adopet.dto.request.RegisterRequest;
import org.unipi.adopet.dto.response.MeResponse;

public interface AuthService {

    MeResponse register(RegisterRequest request);
}
