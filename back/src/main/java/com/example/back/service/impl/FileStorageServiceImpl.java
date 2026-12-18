package com.example.back.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.exam.service.FileStorageService;
import com.exam.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Set<String> IMAGE_EXT = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "bmp"
    ));
    private static final Set<String> DOC_EXT = new HashSet<>(Arrays.asList(
            "pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "zip", "rar", "txt"
    ));

    @Value("${upload.base-path:uploads}")
    private String basePath;

    @Autowired
    private SysConfigService configService;

    @Override
    public Map<String, Object> storeImage(MultipartFile file, String category) {
        long maxMb = configService.getIntValue("max_upload_size", 0);
        long maxBytes = maxMb > 0 ? maxMb * 1024L * 1024L : Long.MAX_VALUE;
        return store(file, "images/" + sanitizeCategory(category), IMAGE_EXT, maxBytes);
    }

    @Override
    public Map<String, Object> storeDocument(MultipartFile file) {
        long maxMb = configService.getIntValue("max_upload_size", 0);
        long maxBytes = maxMb > 0 ? maxMb * 1024L * 1024L : Long.MAX_VALUE;
        return store(file, "files", DOC_EXT, maxBytes);
    }

    private Map<String, Object> store(MultipartFile file, String subDir, Set<String> allowedExt, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超出限制");
        }
        String originalName = file.getOriginalFilename();
        String ext = getExtension(originalName);
        if (!allowedExt.contains(ext)) {
            throw new IllegalArgumentException("不支持的文件类型: " + ext);
        }
        String storedName = IdUtil.simpleUUID() + "." + ext;
        Path dir = resolveBasePath().resolve(subDir.replace("/", java.io.File.separator));
        FileUtil.mkdir(dir.toFile());
        Path target = dir.resolve(storedName);
        try {
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new IllegalStateException("文件保存失败", e);
        }
        String relativePath = "/uploads/" + subDir.replace("\\", "/") + "/" + storedName;
        Map<String, Object> result = new HashMap<>();
        result.put("path", relativePath);
        result.put("fileName", originalName);
        result.put("fileSize", file.getSize());
        result.put("fileType", ext);
        return result;
    }

    private Path resolveBasePath() {
        return Paths.get(basePath).toAbsolutePath().normalize();
    }

    private String sanitizeCategory(String category) {
        if (StrUtil.isBlank(category)) {
            return "common";
        }
        return category.replaceAll("[^a-zA-Z0-9_-]", "");
    }

    private String getExtension(String filename) {
        if (StrUtil.isBlank(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
