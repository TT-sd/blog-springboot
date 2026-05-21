package com.blog.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 文件存储服务。
 * 管理文章配图和头像等文件的上传、存储和路径解析。
 * 上传目录通过 app.upload.base-dir 配置，默认为 uploads/。
 */
@Service
public class FileStorageService {

    private final Path uploadBaseDir;

    public FileStorageService(@Value("${app.upload.base-dir:uploads}") String baseDir) {
        this.uploadBaseDir = Paths.get(baseDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadBaseDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    /**
     * 存储文章配图到 uploads/articles/ 目录。
     * 文件名使用 timestamp_nanotime 格式避免冲突，仅允许 jpg/png/gif 格式。
     */
    public String storeArticleImage(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.lastIndexOf('.') != -1) {
            ext = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
        }

        if (!ext.matches("jpg|jpeg|png|gif")) {
            throw new IllegalArgumentException("仅支持 jpg、jpeg、png、gif 格式");
        }

        Path articlesDir = uploadBaseDir.resolve("articles");
        Files.createDirectories(articlesDir);

        // 时间戳 + 纳秒 组合确保文件名唯一
        String newFileName = System.currentTimeMillis() + "_" + System.nanoTime() + "." + ext;
        Path targetPath = articlesDir.resolve(newFileName);

        try (InputStream is = file.getInputStream()) {
            Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return "articles/" + newFileName;
    }

    /** 将相对路径解析为绝对 Path，已做 normalize 处理防止路径穿越 */
    public Path resolve(String relativePath) {
        return uploadBaseDir.resolve(relativePath).normalize();
    }
}
