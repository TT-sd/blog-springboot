package com.blog.controller;

import com.blog.entity.User;
import com.blog.repository.ReadHistoryRepository;
import com.blog.service.ArticleService;
import com.blog.service.CategoryService;
import com.blog.service.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页控制器。
 * 展示最新 10 篇文章、全部分类，登录用户额外展示最近 5 条阅读历史。
 */
@Controller
public class IndexController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final ReadHistoryRepository readHistoryRepository;
    private final UserService userService;

    public IndexController(ArticleService articleService, CategoryService categoryService,
                           ReadHistoryRepository readHistoryRepository, UserService userService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.readHistoryRepository = readHistoryRepository;
        this.userService = userService;
    }

    @GetMapping({"/", "/index"})
    public String index(Model model, Authentication auth) {
        model.addAttribute("articles",
                articleService.listAll(PageRequest.of(0, 10)).getContent());
        model.addAttribute("categories", categoryService.listAll());

        if (auth != null) {
            User user = userService.findByUsername(auth.getName()).orElse(null);
            if (user != null) {
                model.addAttribute("readHistory",
                        readHistoryRepository.findByUserWithArticleOrderByReadTimeDesc(
                                user, PageRequest.of(0, 5)).getContent());
            }
        }

        return "index";
    }
}
