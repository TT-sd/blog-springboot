package com.blog.controller;

import com.blog.service.FileStorageService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 上传文件通配控制器。
 * 匹配 /uploads/** 路径，将请求映射到文件存储目录中的文件。
 * 包含路径穿越防护。
 */
@Controller
public class UploadsController {

    private final FileStorageService fileStorageService;

    public UploadsController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /** 通配匹配 /uploads/**，从 URI 中提取相对路径后提供服务 */
    @GetMapping("/uploads/**")
    @ResponseBody
    public ResponseEntity<Resource> serve(HttpServletRequest request) throws IOException {
        String uri = request.getRequestURI();
        // 截取 /uploads/ 之后的路径部分作为相对路径
        String relative = uri.substring(uri.indexOf("/uploads/") + 9);

        // 路径穿越防护
        if (relative.contains("..") || relative.contains(":\\")) {
            return ResponseEntity.status(403).build();
        }

        Path filePath = fileStorageService.resolve(relative);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String fn = filePath.getFileName().toString();
        String ext = fn.contains(".") ? fn.substring(fn.lastIndexOf('.') + 1).toLowerCase() : "";
        MediaType mt = switch (ext) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };

        InputStream is = Files.newInputStream(filePath);
        return ResponseEntity.ok().contentType(mt).body(new InputStreamResource(is));
    }
}
