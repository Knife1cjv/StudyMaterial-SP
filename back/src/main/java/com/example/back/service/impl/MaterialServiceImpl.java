package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.*;
import com.exam.mapper.*;
import com.exam.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {

    @Autowired
    private MaterialMapper materialMapper;

    @Autowired
    private MaterialCategoryMapper categoryMapper;

    @Autowired
    private ExamSubjectMapper subjectMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private MaterialLikeMapper likeMapper;

    @Override
    public IPage<Material> pageMaterialsByUser(Long userId, Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Material::getUserId, userId);
        if (status != null) {
            wrapper.eq(Material::getStatus, status);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        IPage<Material> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(m -> {
            if (m.getUserId() != null) {
                m.setUser(userMapper.selectById(m.getUserId()));
            }
            if (m.getCategoryId() != null) {
                m.setCategory(categoryMapper.selectById(m.getCategoryId()));
            }
            if (m.getSubjectId() != null) {
                m.setSubject(subjectMapper.selectById(m.getSubjectId()));
            }
        });
        return result;
    }

    @Override
    public IPage<Material> pageMaterials(Integer page, Integer size, String keyword, Long categoryId, Long subjectId, Integer status, Integer targetYear) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Material::getTitle, keyword)
                    .or().like(Material::getDescription, keyword)
                    .or().like(Material::getTags, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(Material::getCategoryId, categoryId);
        }
        if (subjectId != null) {
            wrapper.eq(Material::getSubjectId, subjectId);
        }
        if (status != null) {
            wrapper.eq(Material::getStatus, status);
        }
        if (targetYear != null) {
            wrapper.eq(Material::getTargetYear, targetYear);
        }
        wrapper.orderByDesc(Material::getIsTop).orderByDesc(Material::getCreateTime);
        IPage<Material> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(m -> {
            if (m.getUserId() != null) {
                m.setUser(userMapper.selectById(m.getUserId()));
            }
            if (m.getCategoryId() != null) {
                m.setCategory(categoryMapper.selectById(m.getCategoryId()));
            }
            if (m.getSubjectId() != null) {
                m.setSubject(subjectMapper.selectById(m.getSubjectId()));
            }
        });
        return result;
    }

    @Override
    public boolean createMaterial(Material material) {
        if (material.getPrice() == null) {
            material.setPrice(0);
        }
        material.setDownloadCount(0);
        material.setViewCount(0);
        material.setLikeCount(0);
        material.setStatus(0);
        material.setIsTop(0);
        material.setIsHot(0);
        boolean saved = save(material);
        if (saved && material.getUserId() != null) {
            SysUser user = userMapper.selectById(material.getUserId());
            if (user != null) {
                user.setUploadCount(user.getUploadCount() + 1);
                userMapper.updateById(user);
            }
        }
        return saved;
    }

    @Override
    public boolean updateMaterialByOwner(Long userId, Long id, Material material) {
        Material existing = getById(id);
        if (existing == null || userId == null || !userId.equals(existing.getUserId())) {
            return false;
        }
        existing.setTitle(material.getTitle());
        existing.setDescription(material.getDescription());
        existing.setContent(material.getContent());
        existing.setCategoryId(material.getCategoryId());
        existing.setSubjectId(material.getSubjectId());
        existing.setFileUrl(material.getFileUrl());
        existing.setFileName(material.getFileName());
        existing.setFileSize(material.getFileSize());
        existing.setFileType(material.getFileType());
        existing.setCoverImage(material.getCoverImage());
        existing.setPrice(material.getPrice() != null ? material.getPrice() : 0);
        existing.setTags(material.getTags());
        existing.setTargetYear(material.getTargetYear());
        existing.setStatus(0);
        existing.setAuditRemark(null);
        existing.setAuditTime(null);
        existing.setAuditorId(null);
        return updateById(existing);
    }

    @Override
    public boolean auditMaterial(Long id, Integer status, String remark, Long auditorId) {
        Material material = getById(id);
        if (material == null) {
            return false;
        }
        material.setStatus(status);
        material.setAuditRemark(remark);
        material.setAuditTime(LocalDateTime.now());
        material.setAuditorId(auditorId);
        return updateById(material);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMaterials", count());
        stats.put("approvedMaterials", materialMapper.countApproved());
        stats.put("pendingMaterials", materialMapper.countPending());
        stats.put("totalDownloads", materialMapper.totalDownloads());
        stats.put("totalViews", materialMapper.totalViews());
        stats.put("statusBreakdown", materialMapper.countByStatus());
        return stats;
    }

    @Override
    public List<Material> listHotMaterials(int size) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Material::getStatus, 1)
                .orderByDesc(Material::getIsHot)
                .orderByDesc(Material::getDownloadCount)
                .orderByDesc(Material::getViewCount)
                .last("LIMIT " + size);
        List<Material> list = list(wrapper);
        fillMaterialRelations(list);
        return list;
    }

    @Override
    public List<Material> listLatestMaterials(int size) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Material::getStatus, 1)
                .orderByDesc(Material::getCreateTime)
                .last("LIMIT " + size);
        List<Material> list = list(wrapper);
        fillMaterialRelations(list);
        return list;
    }

    @Override
    public List<Integer> listTargetYears() {
        Set<Integer> years = new TreeSet<>(Comparator.reverseOrder());
        List<Integer> fromMaterial = materialMapper.listTargetYears();
        if (fromMaterial != null) {
            years.addAll(fromMaterial);
        }
        List<Integer> fromUser = materialMapper.listUserTargetYears();
        if (fromUser != null) {
            years.addAll(fromUser);
        }
        return new ArrayList<>(years);
    }

    private void fillMaterialRelations(List<Material> materials) {
        materials.forEach(m -> {
            if (m.getUserId() != null) {
                m.setUser(userMapper.selectById(m.getUserId()));
            }
            if (m.getCategoryId() != null) {
                m.setCategory(categoryMapper.selectById(m.getCategoryId()));
            }
            if (m.getSubjectId() != null) {
                m.setSubject(subjectMapper.selectById(m.getSubjectId()));
            }
        });
    }

    @Override
    public List<Map<String, Object>> getMonthlyStats(String startDate) {
        return materialMapper.countByMonth(startDate);
    }

    @Override
    public List<Map<String, Object>> getCategoryStats() {
        List<Map<String, Object>> raw = materialMapper.countByCategory();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : raw) {
            Object categoryKey = row.get("category_id");
            if (categoryKey == null) {
                categoryKey = row.get("categoryId");
            }
            Number countNum = row.get("count") instanceof Number ? (Number) row.get("count") : null;
            int count = countNum != null ? countNum.intValue() : 0;
            String name = "未分类";
            if (categoryKey instanceof Number) {
                MaterialCategory category = categoryMapper.selectById(((Number) categoryKey).longValue());
                if (category != null && category.getName() != null) {
                    name = category.getName();
                }
            }
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("count", count);
            result.add(item);
        }
        return result;
    }

    @Override
    public boolean incrementViewCount(Long id) {
        Material material = getById(id);
        if (material == null) {
            return false;
        }
        material.setViewCount(material.getViewCount() + 1);
        return updateById(material);
    }

    @Override
    public boolean incrementDownloadCount(Long id) {
        Material material = getById(id);
        if (material == null) {
            return false;
        }
        material.setDownloadCount(material.getDownloadCount() + 1);
        return updateById(material);
    }

    @Override
    public Material getDetail(Long id) {
        Material material = getById(id);
        if (material == null) {
            return null;
        }
        if (material.getUserId() != null) {
            material.setUser(userMapper.selectById(material.getUserId()));
        }
        if (material.getCategoryId() != null) {
            material.setCategory(categoryMapper.selectById(material.getCategoryId()));
        }
        if (material.getSubjectId() != null) {
            material.setSubject(subjectMapper.selectById(material.getSubjectId()));
        }
        return material;
    }

    @Override
    public boolean deleteMaterialByAdmin(Long id) {
        if (id == null) {
            return false;
        }
        Material material = getById(id);
        if (material == null) {
            return false;
        }
        return removeById(id);
    }

    @Override
    public boolean deleteMaterialByOwner(Long userId, Long id) {
        if (userId == null || id == null) {
            return false;
        }
        Material material = getById(id);
        if (material == null || !userId.equals(material.getUserId())) {
            return false;
        }
        if (!removeById(id)) {
            return false;
        }
        SysUser user = userMapper.selectById(userId);
        if (user != null && user.getUploadCount() != null && user.getUploadCount() > 0) {
            user.setUploadCount(user.getUploadCount() - 1);
            userMapper.updateById(user);
        }
        return true;
    }
}
