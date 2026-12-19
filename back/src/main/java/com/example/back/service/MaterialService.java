package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Material;

import java.util.List;
import java.util.Map;

public interface MaterialService extends IService<Material> {

    IPage<Material> pageMaterials(Integer page, Integer size, String keyword, Long categoryId, Long subjectId, Integer status, Integer targetYear);

    IPage<Material> pageMaterialsByUser(Long userId, Integer page, Integer size, Integer status);

    boolean createMaterial(Material material);

    /** 上传者修改资料，保存后变为待审核 */
    boolean updateMaterialByOwner(Long userId, Long id, Material material);

    boolean auditMaterial(Long id, Integer status, String remark, Long auditorId);

    Map<String, Object> getStatistics();

    List<Map<String, Object>> getMonthlyStats(String startDate);

    List<Map<String, Object>> getCategoryStats();

    List<Material> listHotMaterials(int size);

    List<Material> listLatestMaterials(int size);

    List<Integer> listTargetYears();

    boolean incrementViewCount(Long id);

    boolean incrementDownloadCount(Long id);

    Material getDetail(Long id);

    /** 管理员删除任意资料（逻辑删除） */
    boolean deleteMaterialByAdmin(Long id);

    /** 上传者删除自己的资料（逻辑删除） */
    boolean deleteMaterialByOwner(Long userId, Long id);
}
