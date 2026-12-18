package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.DownloadRecord;
import com.exam.entity.Material;
import com.exam.entity.SysUser;
import com.exam.mapper.DownloadRecordMapper;
import com.exam.mapper.MaterialMapper;
import com.exam.mapper.SysUserMapper;
import com.exam.service.DownloadRecordService;
import com.exam.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DownloadRecordServiceImpl extends ServiceImpl<DownloadRecordMapper, DownloadRecord> implements DownloadRecordService {

    @Autowired
    private DownloadRecordMapper downloadRecordMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysConfigService configService;

    @Override
    @Transactional
    public boolean downloadMaterial(Long userId, Long materialId) {
        Material material = materialMapper.selectById(materialId);
        if (material == null || material.getStatus() != 1) {
            return false;
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        if (user.getPoints() < material.getPrice()) {
            return false;
        }
        user.setPoints(user.getPoints() - material.getPrice());
        user.setDownloadCount(user.getDownloadCount() + 1);
        userMapper.updateById(user);

        material.setDownloadCount(material.getDownloadCount() + 1);
        materialMapper.updateById(material);

        if (material.getUserId() != null && material.getUserId() != userId) {
            SysUser uploader = userMapper.selectById(material.getUserId());
            if (uploader != null) {
                int uploadReward = configService.getIntValue("upload_points", 0);
                uploader.setPoints(uploader.getPoints() + uploadReward);
                userMapper.updateById(uploader);
            }
        }

        DownloadRecord record = new DownloadRecord();
        record.setUserId(userId);
        record.setMaterialId(materialId);
        record.setPointsCost(material.getPrice());
        return save(record);
    }

    @Override
    @Transactional
    public boolean downloadMaterialAsGuest(Long materialId) {
        Material material = materialMapper.selectById(materialId);
        if (material == null || material.getStatus() == null || material.getStatus() != 1) {
            return false;
        }
        material.setDownloadCount(material.getDownloadCount() + 1);
        materialMapper.updateById(material);
        return true;
    }

    @Override
    public IPage<DownloadRecord> pageUserDownloads(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<DownloadRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DownloadRecord::getUserId, userId)
               .orderByDesc(DownloadRecord::getCreateTime);
        IPage<DownloadRecord> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(r -> {
            Material material = materialMapper.selectById(r.getMaterialId());
            r.setMaterial(material);
        });
        return result;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDownloads", downloadRecordMapper.countAll());
        stats.put("totalPointsCost", downloadRecordMapper.totalPointsCost());
        return stats;
    }

    @Override
    public List<Map<String, Object>> getMonthlyStats(String startDate) {
        return downloadRecordMapper.countByMonth(startDate);
    }
}
