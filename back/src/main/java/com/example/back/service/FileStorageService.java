package com.example.back.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface FileStorageService {

    Map<String, Object> storeImage(MultipartFile file, String category);

    Map<String, Object> storeDocument(MultipartFile file);
}
