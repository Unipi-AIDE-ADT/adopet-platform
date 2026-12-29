package org.unipi.adopet.service;

import org.unipi.adopet.dto.request.SubmitApplicationRequest;
import org.unipi.adopet.dto.response.ApplicationResponse;
import org.unipi.adopet.dto.response.SubmitApplicationResponse;

import java.util.List;

public interface ApplicationService {

    SubmitApplicationResponse submit(String userId, SubmitApplicationRequest request);
    List<ApplicationResponse> mine(String userId);
    void withdraw(String userId, String applicationId);
    /** Approved applications, newest decision first. */
    List<ApplicationResponse> adoptions(String userId);

}
