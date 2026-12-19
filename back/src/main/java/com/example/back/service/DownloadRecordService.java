package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.DownloadRecord;

import java.util.List;
import java.util.Map;

public interface DownloadRecordService extends IService<DownloadRecord> {

    boolean downloadMaterial(Long userId, Long materialId);

    /** 未登录用户下载（不扣积分、不写用户下载记录） */
    boolean downloadMaterialAsGuest(Long materialId);

    IPage<DownloadRecord> pageUserDownloads(Long userId, Integer page, Integer size);

    Map<String, Object> getStatistics();

    List<Map<String, Object>> getMonthlyStats(String startDate);
}
