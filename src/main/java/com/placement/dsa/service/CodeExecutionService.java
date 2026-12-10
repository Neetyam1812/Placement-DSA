package com.placement.dsa.service;

import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;

public interface CodeExecutionService {
    CodeExecutionResponse executeCode(CodeExecutionRequest request);
}
