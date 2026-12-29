package org.unipi.adopet.service;

import org.unipi.adopet.dto.request.SubmitApplicationRequest;
import org.unipi.adopet.dto.response.SubmitApplicationResponse;

public interface ApplicationService {

    SubmitApplicationResponse submit(String userId, SubmitApplicationRequest request);
}
