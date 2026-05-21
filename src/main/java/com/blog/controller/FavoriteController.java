package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.Favorite;
import com.blog.entity.User;
import com.blog.repository.FavoriteRepository;
import com.blog.service.ArticleService;
import com.blog.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.format.DateTimeFormatter;

/**
 * 收藏控制器。
 * GET 展示用户收藏列表，POST 通过 action 分发添加/取消收藏操作。
 */
@Controller
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final ArticleService articleService;
    private final UserService userService;

    public FavoriteController(FavoriteRepository favoriteRepository,
                              ArticleService articleService,
                              UserService userService) {
        this.favoriteRepository = favoriteRepository;
        this.articleService = articleService;
        this.userService = userService;
    }

    @GetMapping("/favorites")
    @Transactional(readOnly = true)
    public String favorites(Authentication auth, Model model,
                            @RequestParam(defaultValue = "0") int page) {
        if (auth == null) return "redirect:/login";

        User user = userService.findByUsername(auth.getName()).orElse(null);
        if (user == null) return "redirect:/login";

        Page<Favorite> favPage = favoriteRepository.findByUserWithArticleOrderByFavoriteTimeDesc(
                user, PageRequest.of(page, 10));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        model.addAttribute("favorites", favPage.getContent());
        model.addAttribute("favCount", favoriteRepository.countByUser(user));
        model.addAttribute("page", favPage);
        model.addAttribute("fmt", fmt);
        return "favorites";
    }

    @PostMapping("/favorite")
    @Transactional
    public String doFavorite(@RequestParam String action,
                             @RequestParam Integer articleId,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {
        if (auth == null) return "redirect:/login";

        User user = userService.findByUsername(auth.getName()).orElse(null);
        if (user == null) return "redirect:/login";

        Article article = articleService.findById(articleId).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("error", "文章不存在");
            return "redirect:/favorites";
        }

        if ("add".equals(action)) {
            if (favoriteRepository.existsByUserAndArticle(user, article)) {
                redirectAttributes.addFlashAttribute("error", "该文章已在收藏夹中！");
            } else {
                Favorite fav = new Favorite();
                fav.setUser(user);
                fav.setArticle(article);
                favoriteRepository.save(fav);
                redirectAttributes.addFlashAttribute("msg", "收藏成功！");
            }
        } else if ("remove".equals(action)) {
            favoriteRepository.deleteByUserAndArticle(user, article);
            redirectAttributes.addFlashAttribute("msg", "已取消收藏！");
        }

        return "redirect:/favorites";
    }
}
