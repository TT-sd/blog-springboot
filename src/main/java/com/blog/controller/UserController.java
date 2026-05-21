package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.User;
import com.blog.service.ArticleService;
import com.blog.service.FileStorageService;
import com.blog.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

/**
 * 用户中心控制器。
 * 处理用户中心页面、头像上传和密码修改。
 */
@Controller
public class UserController {

    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final ArticleService articleService;

    public UserController(UserService userService, FileStorageService fileStorageService, ArticleService articleService) {
        this.userService = userService;
        this.fileStorageService = fileStorageService;
        this.articleService = articleService;
    }

    @GetMapping("/userCenter")
    public String userCenter(Authentication auth, Model model,
                             @RequestParam(defaultValue = "0") int page) {
        User user = userService.findByUsername(auth.getName()).orElse(null);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);
        
        Page<Article> articlePage = articleService.listByAuthor(user, PageRequest.of(page, 10));
        model.addAttribute("articlePage", articlePage);
        model.addAttribute("articleCount", articlePage.getTotalElements());
        
        return "user-center";
    }

    @PostMapping("/uploadAvatar")
    public String uploadAvatar(@RequestParam("avatar") MultipartFile file,
                               Authentication auth, RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(auth.getName()).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("uploadError", "请先登录");
            return "redirect:/userCenter";
        }

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("uploadError", "请选择要上传的文件");
            return "redirect:/userCenter";
        }

        try {
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.lastIndexOf('.') != -1) {
                ext = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
            }
            if (!ext.matches("jpg|jpeg|png|gif")) {
                redirectAttributes.addFlashAttribute("uploadError", "仅支持 jpg、jpeg、png、gif 格式");
                return "redirect:/userCenter";
            }

            // 检查文件大小（限制2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute("uploadError", "文件大小不能超过2MB");
                return "redirect:/userCenter";
            }

            String newFileName = user.getId() + "_" + System.currentTimeMillis() + "." + ext;
            String relativePath = "avatars/" + newFileName;

            java.nio.file.Path avatarsDir = fileStorageService.resolve("avatars");
            java.nio.file.Files.createDirectories(avatarsDir);
            java.nio.file.Path target = avatarsDir.resolve(newFileName);
            file.transferTo(target);

            // 数据库中只保存相对路径，避免迁移时路径失效
            userService.updateAvatar(user.getId(), relativePath);
            
            redirectAttributes.addFlashAttribute("uploadMsg", "头像上传成功！");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("uploadError", "文件上传失败: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("uploadError", "上传出错: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:/userCenter";
    }

    @PostMapping("/changePassword")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        if (auth == null) return "redirect:/login";
        User user = userService.findByUsername(auth.getName()).orElse(null);
        if (user == null) return "redirect:/login";

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("passwordError", "新密码至少6位");
            return "redirect:/userCenter";
        }

        boolean ok = userService.changePassword(user.getId(), oldPassword, newPassword);
        if (ok) {
            redirectAttributes.addFlashAttribute("passwordMsg", "密码修改成功");
        } else {
            redirectAttributes.addFlashAttribute("passwordError", "原密码错误");
        }
        return "redirect:/userCenter";
    }
}
