package com.zumaiji.controller;

import com.zumaiji.common.Result;
import com.zumaiji.service.SystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    @GetMapping("/config")
    public Result<Map<String, Object>> getAppConfig() {
        Map<String, Object> config = systemService.getAppConfig();
        return Result.success(config);
    }

    @GetMapping("/enums/{type}")
    public Result<List<Map<String, Object>>> getEnum(@PathVariable String type) {
        List<Map<String, Object>> result = systemService.getEnums(type);
        return Result.success(result);
    }
}
