package com.example.back.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebMvcConfig.class);

    @Value("${upload.base-path:uploads}")
    private String basePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadRoot = resolveUploadRoot();
        String location = uploadRoot.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        log.info("Static uploads mapped: /uploads/** -> {}", uploadRoot);
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }

    /** 兼容从项目根目录或 back 模块目录启动 Spring Boot */
    private Path resolveUploadRoot() {
        Path configured = Paths.get(basePath);
        if (configured.isAbsolute() && Files.isDirectory(configured)) {
            return configured.normalize();
        }
        Path cwd = Paths.get("").toAbsolutePath().normalize();
        Path parent = cwd.getParent();
        Path[] candidates = new Path[]{
                cwd.resolve(basePath),
                cwd.resolve("uploads"),
                cwd.resolve("back").resolve("uploads"),
                parent != null ? parent.resolve(basePath) : null,
                parent != null ? parent.resolve("back").resolve("uploads") : null
        };
        for (Path candidate : candidates) {
            if (candidate != null && Files.isDirectory(candidate)) {
                return candidate.normalize();
            }
        }
        return cwd.resolve(basePath).normalize();
    }
}
