package com.sakura.demoweb.controller;

import com.sakura.democore.common.R;
import com.sakura.democommon.domain.entity.User;
import com.sakura.demoservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${upload.dir:D:/upload/}")
    private String uploadDir;

    @Value("${server.servlet.context-path:/}")
    private String contextPath;

    @Value("${server.port}")
    private String serverPort;

    @Value("${server.address:localhost}")
    private String serverAddress;

    @Autowired
    private UserService userService; // 注入 UserService

    /**
     * 头像上传接口（上传后自动更新用户头像到数据库）
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/upload")
    public R uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 1. 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // 假设用户名是 principal

        if (file.isEmpty()) {
            return R.error().message("请选择要上传的文件");
        }

        // 2. 校验文件类型
        String contentType = file.getContentType();
        if (!"image/jpeg".equals(contentType) && !"image/png".equals(contentType)) {
            return R.error().message("仅支持 JPG/PNG 格式的图片");
        }

        // 3. 校验文件大小（10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return R.error().message("文件大小不能超过 10MB");
        }

        // 4. 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = "avatar_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;

        // 5. 构建路径并保存
        Path uploadPath = Paths.get(uploadDir);
        try {
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(fileName);
            file.transferTo(filePath);
        } catch (IOException e) {
            e.printStackTrace();
            return R.error().message("文件保存失败：" + e.getMessage());
        }

        // 6. 构建可访问的相对路径（前端拼接域名）
        String avatarPath = "/uploads/" + fileName;

        // 7. 更新数据库：把头像路径存入用户表
        boolean updated = userService.updateAvatarByUsername(username, avatarPath);
        if (!updated) {
            return R.error().message("用户不存在，头像未更新");
        }

        // 8. 返回成功结果（使用 R 格式）
        return R.ok()
                .message("上传成功")
                .data("avatar", avatarPath); // 前端可以用这个路径显示图片
    }
}