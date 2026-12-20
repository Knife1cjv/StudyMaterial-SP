package com.example.back.controller;

import com.exam.common.Result;
import com.exam.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload/image")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file,
                                 @RequestParam(defaultValue = "common") String category) {
        try {
            Map<String, Object> data = fileStorageService.storeImage(file, category);
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/upload/document")
    public Result<?> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> data = fileStorageService.storeDocument(file);
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
