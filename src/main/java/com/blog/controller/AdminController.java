package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员后台控制器。
 * 所有接口需要 ROLE_ADMIN 权限；GET 展示仪表盘及各 TAB 页，
 * POST 通过 action 参数分发具体操作（角色管理、用户/文章/评论的增删改查）。
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final ArticleService articleService;
    private final UserService userService;
    private final CommentService commentService;
    private final CategoryService categoryService;

    public AdminController(ArticleService articleService, UserService userService,
                           CommentService commentService, CategoryService categoryService) {
        this.articleService = articleService;
        this.userService = userService;
        this.commentService = commentService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String admin(@RequestParam(defaultValue = "overview") String tab,
                        @RequestParam(defaultValue = "1") int page,
                        HttpSession session, Model model) {

        long articleCount = articleService.count();
        long userCount = userService.count();
        long commentCount = commentService.count();

        model.addAttribute("articleCount", articleCount);
        model.addAttribute("userCount", userCount);
        model.addAttribute("commentCount", commentCount);
        model.addAttribute("currentTab", tab);

        String adminMsg = (String) session.getAttribute("adminMsg");
        String adminError = (String) session.getAttribute("adminError");
        if (adminMsg != null) { model.addAttribute("adminMsg", adminMsg); session.removeAttribute("adminMsg"); }
        if (adminError != null) { model.addAttribute("adminError", adminError); session.removeAttribute("adminError"); }

        if ("users".equals(tab)) {
            model.addAttribute("users", userService.listAll());
        } else if ("articles".equals(tab)) {
            int pageIndex = Math.max(page - 1, 0);
            Page<Article> articlePage = articleService.listAllWithAuthor(PageRequest.of(pageIndex, 10));
            model.addAttribute("pageBean", articlePage);
        } else if ("comments".equals(tab)) {
            int pageIndex = Math.max(page - 1, 0);
            Page<Comment> commentPage = commentService.findAllWithDetails(PageRequest.of(pageIndex, 10));
            model.addAttribute("pageBean", commentPage);
        } else {
            // overview
            model.addAttribute("users", userService.listAll());
            List<Category> categories = categoryService.listAll();
            model.addAttribute("categories", categories);

            Map<Integer, Long> categoryArticleCounts = new HashMap<>();
            for (Category cat : categories) {
                categoryArticleCounts.put(cat.getId(), articleService.countByCategory(cat));
            }
            model.addAttribute("categoryArticleCounts", categoryArticleCounts);
        }

        return "admin/index";
    }

    @PostMapping
    public String adminPost(@RequestParam String action,
                            @RequestParam(required = false) String username,
                            @RequestParam(required = false) String role,
                            @RequestParam(required = false) Integer id,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) String description,
                            @RequestParam(required = false) String tab,
                            HttpSession session) {

        switch (action) {
            case "setRole" -> {
                boolean ok = userService.updateRole(username, role);
                if (ok) session.setAttribute("adminMsg", "用户 " + username + " 角色已更新为 " + role);
                else session.setAttribute("adminError", "更新失败，用户可能不存在: " + username);
            }
            case "deleteUser" -> {
                User user = userService.findById(id);
                if (user != null) {
                    if (userService.deleteUser(id)) session.setAttribute("adminMsg", "用户「" + user.getUsername() + "」已删除");
                    else session.setAttribute("adminError", "删除用户失败");
                }
            }
            case "deleteArticle" -> {
                if (id != null) {
                    // authorId 传 null 跳过所有权检查，管理员可删除任意文章
                    boolean deleted = articleService.deleteByIdAndAuthorId(id, null);
                    if (deleted) {
                        session.setAttribute("adminMsg", "文章已删除");
                    } else {
                        session.setAttribute("adminError", "删除文章失败");
                    }
                }
            }
            case "deleteComment" -> {
                if (id != null) {
                    Comment comment = commentService.findById(id).orElse(null);
                    if (comment != null) {
                        Integer articleId = comment.getArticleId();
                        commentService.deleteById(id);
                        // 删除评论后同步更新文章的评论计数
                        if (articleId != null) {
                            articleService.updateCommentCount(articleId, -1);
                        }
                        session.setAttribute("adminMsg", "评论已删除");
                    } else {
                        session.setAttribute("adminError", "评论不存在");
                    }
                }
            }
            case "addCategory" -> {
                if (name == null || name.trim().isEmpty()) {
                    session.setAttribute("adminError", "分类名称不能为空");
                } else if (categoryService.existsByName(name.trim())) {
                    session.setAttribute("adminError", "分类名称已存在: " + name);
                } else {
                    Category cat = new Category();
                    cat.setName(name.trim());
                    cat.setDescription(description != null ? description.trim() : "");
                    categoryService.save(cat);
                    session.setAttribute("adminMsg", "分类「" + name + "」添加成功");
                }
            }
            case "editCategory" -> {
                if (id != null && name != null && !name.trim().isEmpty()) {
                    Category existing = categoryService.findById(id).orElse(null);
                    if (existing != null) {
                        if (!existing.getName().equals(name.trim()) && categoryService.existsByName(name.trim())) {
                            session.setAttribute("adminError", "分类名称已存在: " + name);
                        } else {
                            existing.setName(name.trim());
                            existing.setDescription(description != null ? description.trim() : "");
                            categoryService.save(existing);
                            session.setAttribute("adminMsg", "分类「" + name + "」更新成功");
                        }
                    }
                }
            }
            case "deleteCategory" -> {
                if (id != null) {
                    Category cat = categoryService.findById(id).orElse(null);
                    if (cat != null) {
                        long count = articleService.countByCategory(cat);
                        // 有关联文章的分类不允许删除
                        if (count > 0) {
                            session.setAttribute("adminError", "分类「" + cat.getName() + "」下有 " + count + " 篇文章，请先移动或删除相关文章");
                        } else {
                            categoryService.delete(id);
                            session.setAttribute("adminMsg", "分类「" + cat.getName() + "」已删除");
                        }
                    }
                }
            }
        }

        return "redirect:/admin" + (tab != null ? "?tab=" + tab : "");
    }
}
