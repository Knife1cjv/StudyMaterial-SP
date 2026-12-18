package com.example.back.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.SysConfig;

import java.util.List;
import java.util.Map;

public interface SysConfigService extends IService<SysConfig> {

    List<SysConfig> listAll();

    boolean updateConfigs(Map<String, String> configs);

    String getConfigValue(String key);

    int getIntValue(String key, int defaultValue);
}
