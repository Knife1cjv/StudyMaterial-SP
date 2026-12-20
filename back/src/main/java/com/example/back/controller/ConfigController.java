package com.example.back.controller;

import com.exam.common.Result;
import com.exam.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/config")
public class ConfigController {

    private static final String[] PUBLIC_KEYS = {
            "site_name", "site_description", "default_avatar", "default_cover"
    };

    @Autowired
    private SysConfigService configService;

    @GetMapping("/public")
    public Result<?> publicConfig() {
        Map<String, String> data = new HashMap<>();
        for (String key : PUBLIC_KEYS) {
            String value = configService.getConfigValue(key);
            if (value != null) {
                data.put(key, value);
            }
        }
        return Result.success(data);
    }
}
