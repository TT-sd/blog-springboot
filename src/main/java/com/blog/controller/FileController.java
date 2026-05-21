package com.blog.controller;

import com.blog.service.FileStorageService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 文件访问控制器。
 * 提供图片展示（/showImage）和文件下载（/download）功能。
 * 包含路径穿越防护和正确的 MIME 类型设置。
 */
@Controller
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /** 图片展示，返回带缓存头的 ResponseEntity，禁止路径穿越 */
    @GetMapping("/showImage")
    @ResponseBody
    public ResponseEntity<Resource> showImage(@RequestParam String path) throws IOException {
        // 路径穿越防护：拒绝含 .. 或盘符的路径
        if (path.contains("..") || path.contains(":\\")) {
            return ResponseEntity.status(403).build();
        }

        Path filePath = fileStorageService.resolve(path);
        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String fileName = filePath.getFileName().toString();
        String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
        MediaType mediaType = switch (ext) {
            case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            case "bmp" -> MediaType.parseMediaType("image/bmp");
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };

        InputStream is = Files.newInputStream(filePath);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(new InputStreamResource(is));
    }

    /** 文件下载，Content-Disposition 使用 UTF-8 编码文件名 */
    @GetMapping("/download")
    @ResponseBody
    public ResponseEntity<Resource> download(@RequestParam String fileName,
                                             @RequestParam String filePath) throws IOException {
        Path path = fileStorageService.resolve(filePath);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        InputStream is = Files.newInputStream(path);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + encoded)
                .contentLength(Files.size(path))
                .body(new InputStreamResource(is));
    }
}
