package com.campus.favorite.controller;

import com.campus.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/internal/health")
    public Result<String> health() {
        return Result.success("ok");
    }
}

