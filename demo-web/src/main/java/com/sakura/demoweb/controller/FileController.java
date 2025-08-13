package com.sakura.demoweb.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Random;
import java.nio.file.Files;


@RestController
@RequestMapping("/file")
public class FileController {

    // 可以配置在 application.yml 或常量类中
    private static final String UPLOAD_DIR = "D:/upload/"; // Windows 示例
    // private static final String UPLOAD_DIR = "/home/uploads/"; // Linux 示例

    @Value("${server.servlet.context-path:/}")
    private String contextPath; // 通常是 "/" 或 "/api"

    @Value("${server.port}")
    private String serverPort;

    @Value("${server.address:localhost}")
    private String serverAddress;

    /**
     * 头像上传接口
     */
    @PreAuthorize("hasAnyAuthority('sys:new:add')")
    @PostMapping("/upload")
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 1. 校验文件是否存在
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "请选择要上传的文件"
            ));
        }

        // 2. 校验文件类型（只允许 JPG/PNG）
        String contentType = file.getContentType();
        if (!"image/jpeg".equals(contentType) && !"image/png".equals(contentType)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "仅支持 JPG/PNG 格式的图片"
            ));
        }

        // 3. 校验文件大小（比如不超过 2MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "文件大小不能超过 10MB"
            ));
        }

        // 4. 生成唯一文件名（防止重名）
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = "avatar_" + System.currentTimeMillis() + "_" + new Random().nextInt(10000) + fileExtension;

        // 5. 构建保存路径
        Path uploadPath = Paths.get(UPLOAD_DIR);
        try {
            // 确保目录存在
            Files.createDirectories(uploadPath);

            // 保存文件
            Path filePath = uploadPath.resolve(newFileName);
            file.transferTo(filePath);

            // 6. 构建可访问的 URL（关键！）
            // 假设你的服务运行在 http://localhost:8080
            String fileUrl = "http://" + serverAddress + ":" + serverPort + contextPath + "/uploads/" + newFileName;

            return ResponseEntity.ok(Map.of(
                    "code", 20000,
                    "data", "/uploads/" + newFileName, // 前端可以用这个路径显示图片
                    "message", "上传成功"
            ));
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "code", 500,
                    "message", "文件保存失败: " + e.getMessage()
            ));
        }
    }
}
