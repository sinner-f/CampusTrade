package com.campus.ai.service;

import com.campus.ai.dto.GenerateDescriptionRequest;
import com.campus.ai.dto.GenerateDescriptionResponse;

public interface AiGenerateService {
    GenerateDescriptionResponse generate(GenerateDescriptionRequest request);
}
