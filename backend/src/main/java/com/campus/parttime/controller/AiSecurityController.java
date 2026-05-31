package com.campus.parttime.controller;

import com.campus.parttime.common.Result;
import com.campus.parttime.dto.AiCheckRequest;
import com.campus.parttime.dto.AiCheckResponse;
import com.campus.parttime.service.AiSecurityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * AI 企业安全核查控制器
 */
@RestController
@RequestMapping("/api/ai")
public class AiSecurityController {

    @Autowired
    private AiSecurityService aiSecurityService;

    /**
     * 执行企业安全核查
     * POST /api/ai/check
     */
    @PostMapping("/check")
    public Result<AiCheckResponse> checkCompany(@RequestBody AiCheckRequest request) {
        AiCheckResponse resp = aiSecurityService.checkCompany(request);
        return Result.success(resp);
    }
}
