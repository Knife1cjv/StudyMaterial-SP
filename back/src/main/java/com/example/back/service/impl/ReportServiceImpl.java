package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Comment;
import com.exam.entity.Material;
import com.exam.entity.Report;
import com.exam.entity.SysUser;
import com.exam.mapper.ReportMapper;
import com.exam.mapper.SysUserMapper;
import com.exam.service.CommentService;
import com.exam.service.MaterialService;
import com.exam.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private CommentService commentService;

    @Override
    public boolean addReport(Report report) {
        report.setStatus(0);
        return save(report);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleReport(Long id, Integer status, String remark, Long handlerId, Integer action) {
        Report report = getById(id);
        if (report == null) {
            return false;
        }
        if (report.getStatus() != null && report.getStatus() != 0) {
            return false;
        }
        report.setStatus(status);
        report.setHandleRemark(remark);
        report.setHandlerId(handlerId);
        report.setHandleTime(LocalDateTime.now());
        if (!updateById(report)) {
            return false;
        }
        if (status != null && status == 1) {
            applyHandleAction(report, action == null ? 0 : action);
        }
        return true;
    }

    /** 举报通过后的可选处置 */
    private void applyHandleAction(Report report, int action) {
        if (action == 0) {
            return;
        }
        Integer targetType = report.getTargetType();
        Long targetId = report.getTargetId();
        if (targetType == null || targetId == null) {
            return;
        }
        if (action == 1) {
            if (targetType == 1) {
                materialService.deleteMaterialByAdmin(targetId);
            } else if (targetType == 2) {
                commentService.removeById(targetId);
            }
            return;
        }
        if (action == 2) {
            if (targetType == 3) {
                disableRegularUser(targetId);
            } else if (targetType == 1) {
                Material material = materialService.getById(targetId);
                if (material != null) {
                    disableRegularUser(material.getUserId());
                }
            } else if (targetType == 2) {
                Comment comment = commentService.getById(targetId);
                if (comment != null) {
                    disableRegularUser(comment.getUserId());
                }
            }
        }
    }

    private void disableRegularUser(Long userId) {
        if (userId == null) {
            return;
        }
        SysUser user = userMapper.selectById(userId);
        if (user != null && user.getRole() != null && user.getRole() == 0) {
            user.setStatus(0);
            userMapper.updateById(user);
        }
    }

    @Override
    public IPage<Report> pageReports(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByDesc(Report::getCreateTime);
        IPage<Report> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(r -> {
            SysUser reporter = userMapper.selectById(r.getReporterId());
            r.setReporter(reporter);
            if (r.getHandlerId() != null) {
                r.setHandler(userMapper.selectById(r.getHandlerId()));
            }
        });
        return result;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalReports", count());
        stats.put("pendingReports", reportMapper.countPending());
        return stats;
    }
}
