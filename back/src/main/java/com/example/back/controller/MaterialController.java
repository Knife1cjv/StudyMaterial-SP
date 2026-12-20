package com.example.back.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.exam.common.LoginUser;
import com.exam.common.MaterialDownloadUrls;
import com.exam.common.Result;
import com.exam.service.SysConfigService;
import com.exam.entity.Material;
import com.exam.service.*;
import com.exam.entity.SysUser;
import com.exam.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private DownloadRecordService downloadRecordService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private MaterialLikeService likeService;

    @Autowired
    private SysConfigService configService;

    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Integer targetYear) {
        IPage<Material> result = materialService.pageMaterials(page, size, keyword, categoryId, subjectId, 1, targetYear);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id,
                           @AuthenticationPrincipal LoginUser loginUser) {
        Material material = materialService.getDetail(id);
        if (material == null) {
            return Result.error("资料不存在");
        }
        if (material.getStatus() == null || material.getStatus() != 1) {
            boolean allowed = loginUser != null
                    && (material.getUserId() != null && material.getUserId().equals(loginUser.getUserId())
                    || (loginUser.getRole() != null && loginUser.getRole() >= 1));
            if (!allowed) {
                return Result.error("资料未上架或审核中");
            }
        }
        materialService.incrementViewCount(id);
        if (loginUser != null) {
            material.setIsFavorited(favoriteService.isFavorited(loginUser.getUserId(), id));
            material.setIsLiked(likeService.isLiked(loginUser.getUserId(), id));
        }
        return Result.success(material);
    }

    @PostMapping("/download/{id}")
    public Result<?> download(@PathVariable Long id,
                             @AuthenticationPrincipal LoginUser loginUser) {
        boolean success;
        if (loginUser == null) {
            success = downloadRecordService.downloadMaterialAsGuest(id);
        } else {
            success = downloadRecordService.downloadMaterial(loginUser.getUserId(), id);
        }
        if (success) {
            Material material = materialService.getById(id);
            Map<String, Object> data = new HashMap<>();
            String resolved = MaterialDownloadUrls.resolve(
                    material.getFileUrl(),
                    configService.getConfigValue("default_download_url"));
            data.put("fileUrl", resolved);
            data.put("fileName", material.getFileName());
            data.put("external", MaterialDownloadUrls.isExternalUrl(resolved));
            return Result.success(data);
        }
        if (loginUser == null) {
            return Result.error("资料不存在或未上架");
        }
        return Result.error("积分不足或资料不存在");
    }

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal LoginUser loginUser,
                        @RequestBody Material material) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        String validateError = validateUserMaterialPayload(material);
        if (validateError != null) {
            return Result.error(validateError);
        }
        normalizeUserMaterialPayload(material);
        material.setUserId(loginUser.getUserId());
        boolean success = materialService.createMaterial(material);
        if (success) {
            return Result.success("上传成功，等待审核");
        }
        return Result.error("上传失败");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id,
                            @AuthenticationPrincipal LoginUser loginUser,
                            @RequestBody Material material) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        String validateError = validateUserMaterialPayload(material);
        if (validateError != null) {
            return Result.error(validateError);
        }
        normalizeUserMaterialPayload(material);
        if (materialService.updateMaterialByOwner(loginUser.getUserId(), id, material)) {
            return Result.success("修改成功，已重新提交审核");
        }
        return Result.error("修改失败或无权操作");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id,
                            @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        if (materialService.deleteMaterialByOwner(loginUser.getUserId(), id)) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败或无权操作");
    }

    @PostMapping("/favorite/{id}")
    public Result<?> favorite(@PathVariable Long id,
                             @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        boolean isFavorited = favoriteService.isFavorited(loginUser.getUserId(), id);
        if (isFavorited) {
            favoriteService.removeFavorite(loginUser.getUserId(), id);
            return Result.success(false);
        } else {
            favoriteService.addFavorite(loginUser.getUserId(), id);
            return Result.success(true);
        }
    }

    @PostMapping("/like/{id}")
    public Result<?> like(@PathVariable Long id,
                         @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        boolean isLiked = likeService.toggleLike(loginUser.getUserId(), id);
        return Result.success(isLiked);
    }

    @GetMapping("/comments/{id}")
    public Result<?> comments(@PathVariable Long id,
                             @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(commentService.pageMaterialComments(id, page, size));
    }

    @GetMapping("/my-uploads")
    public Result<?> myUploads(@AuthenticationPrincipal LoginUser loginUser,
                              @RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(required = false) Integer status) {
        IPage<Material> result = materialService.pageMaterialsByUser(loginUser.getUserId(), page, size, status);
        return Result.success(result);
    }

    @GetMapping("/hot")
    public Result<?> hot(@RequestParam(defaultValue = "10") Integer size) {
        return Result.success(materialService.listHotMaterials(size));
    }

    @GetMapping("/latest")
    public Result<?> latest(@RequestParam(defaultValue = "10") Integer size) {
        return Result.success(materialService.listLatestMaterials(size));
    }

    private String validateUserMaterialPayload(Material material) {
        if (material.getTitle() == null || material.getTitle().trim().isEmpty()) {
            return "标题不能为空";
        }
        if (!MaterialDownloadUrls.isValidUserDownloadLink(material.getFileUrl())) {
            return "请填写下载链接或说明";
        }
        if (material.getCoverImage() != null
                && (material.getCoverImage().startsWith("http://") || material.getCoverImage().startsWith("https://"))) {
            return "请使用本地上传的封面图片";
        }
        return null;
    }

    private void normalizeUserMaterialPayload(Material material) {
        material.setTitle(material.getTitle().trim());
        material.setFileUrl(material.getFileUrl().trim());
        if (material.getFileName() == null || material.getFileName().isEmpty()) {
            material.setFileName("网盘下载");
        }
        if (material.getFileType() == null || material.getFileType().isEmpty()) {
            material.setFileType("link");
        }
    }
}
