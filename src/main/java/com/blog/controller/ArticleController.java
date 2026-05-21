package com.blog.controller;

import com.blog.entity.*;
import com.blog.repository.ArticleLikeRepository;
import com.blog.repository.ReadHistoryRepository;
import com.blog.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 文章控制器。
 * 处理文章列表、详情、发布/编辑、评论、点赞和图片上传。
 * 评论和点赞需要登录，发布/编辑需要作者权限。
 */
@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final CommentService commentService;
    private final CaptchaService captchaService;
    private final FileStorageService fileStorageService;
    private final ArticleLikeRepository articleLikeRepository;
    private final ReadHistoryRepository readHistoryRepository;

    public ArticleController(ArticleService articleService, CategoryService categoryService,
                             UserService userService, CommentService commentService,
                             CaptchaService captchaService, FileStorageService fileStorageService,
                             ArticleLikeRepository articleLikeRepository,
                             ReadHistoryRepository readHistoryRepository) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.commentService = commentService;
        this.captchaService = captchaService;
        this.fileStorageService = fileStorageService;
        this.articleLikeRepository = articleLikeRepository;
        this.readHistoryRepository = readHistoryRepository;
    }

    @GetMapping("/articleList")
    public String articleList(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(required = false) Integer categoryId,
                              @RequestParam(required = false) Integer userId,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String msg,
                              @RequestParam(required = false) String error,
                              Model model) {

        if (msg != null) model.addAttribute("msg", msg);
        if (error != null) model.addAttribute("error", error);

        int pageIndex = Math.max(page - 1, 0);
        PageRequest pageable = PageRequest.of(pageIndex, 5);

        Page<Article> articlePage;
        
        // 搜索功能
        if (keyword != null && !keyword.trim().isEmpty()) {
            articlePage = articleService.searchByKeyword(keyword, pageable);
            model.addAttribute("keyword", keyword);
        } else if (categoryId != null) {
            var category = categoryService.findById(categoryId).orElse(null);
            if (category != null) {
                articlePage = articleService.listByCategory(category, pageable);
                model.addAttribute("currentCategory", category);
                model.addAttribute("categoryId", categoryId);
            } else {
                articlePage = articleService.listAllWithAuthor(pageable);
            }
        } else if (userId != null) {
            User user = userService.findById(userId);
            if (user != null) {
                articlePage = articleService.listByAuthor(user, pageable);
                model.addAttribute("userId", userId);
            } else {
                articlePage = articleService.listAllWithAuthor(pageable);
            }
        } else {
            articlePage = articleService.listAllWithAuthor(pageable);
        }

        // 若请求的页码超出总页数，回退到最后一页
        if (articlePage.getTotalPages() > 0 && pageIndex >= articlePage.getTotalPages()) {
            pageable = PageRequest.of(Math.max(articlePage.getTotalPages() - 1, 0), 5);
            if (keyword != null && !keyword.trim().isEmpty()) {
                articlePage = articleService.searchByKeyword(keyword, pageable);
            } else if (categoryId != null) {
                var category = categoryService.findById(categoryId).orElse(null);
                articlePage = category != null ? articleService.listByCategory(category, pageable) : articleService.listAllWithAuthor(pageable);
            } else if (userId != null) {
                User user = userService.findById(userId);
                articlePage = user != null ? articleService.listByAuthor(user, pageable) : articleService.listAllWithAuthor(pageable);
            } else {
                articlePage = articleService.listAllWithAuthor(pageable);
            }
        }

        model.addAttribute("pageBean", articlePage);
        model.addAttribute("categories", categoryService.listAll());
        return "article-list";
    }

    @GetMapping("/articleDetail")
    public String articleDetail(@RequestParam Integer id,
                                @RequestParam(defaultValue = "1") int commentPage,
                                @RequestParam(required = false) String msg,
                                @RequestParam(required = false) String error,
                                Authentication auth,
                                HttpSession session, Model model) {
        Article article = articleService.findByIdWithAuthor(id).orElse(null);

        if (article == null) {
            model.addAttribute("error", "文章不存在");
            return "article-detail";
        }

        // 阅读计数原子递增
        articleService.incrementReadCount(id);

        if (auth != null) {
            User currentUser = userService.findByUsername(auth.getName()).orElse(null);
            if (currentUser != null) {
                // 记录阅读历史
                ReadHistory history = new ReadHistory();
                history.setUser(currentUser);
                history.setArticle(article);
                readHistoryRepository.save(history);

                boolean liked = articleLikeRepository.existsByUserAndArticle(currentUser, article);
                model.addAttribute("liked", liked);
            }
        }
        model.addAttribute("likeCount", articleLikeRepository.countByArticle(article));

        if (msg != null) model.addAttribute("msg", msg);
        if (error != null) model.addAttribute("error", error);

        String commentError = (String) session.getAttribute("commentError");
        String commentSuccess = (String) session.getAttribute("commentSuccess");
        if (commentError != null) { model.addAttribute("commentError", commentError); session.removeAttribute("commentError"); }
        if (commentSuccess != null) { model.addAttribute("commentSuccess", commentSuccess); session.removeAttribute("commentSuccess"); }

        int pageIndex = Math.max(commentPage - 1, 0);
        Page<Comment> commentPageObj = commentService.findByArticleId(id, PageRequest.of(pageIndex, 5));

        model.addAttribute("article", article);
        model.addAttribute("author", article.getAuthor());
        model.addAttribute("commentPageBean", commentPageObj);
        return "article-detail";
    }

    @GetMapping("/publishArticle")
    public String publishArticlePage(@RequestParam(required = false) Integer id,
                                     Authentication auth, Model model) {
        if (id != null) {
            Article article = articleService.findByIdWithAuthor(id).orElse(null);
            if (article != null) {
                if (!article.getAuthor().getUsername().equals(auth.getName())) {
                    return "redirect:/articleList?error=无权编辑此文章";
                }
                model.addAttribute("article", article);
            }
        }
        model.addAttribute("categories", categoryService.listAll());
        return "publish-article";
    }

    @PostMapping("/publishArticle")
    public String publishArticle(@RequestParam String title,
                                 @RequestParam String content,
                                 @RequestParam(required = false) Integer categoryId,
                                 @RequestParam(required = false) Integer id,
                                 Authentication auth, Model model) {
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);
        if (user == null) return "redirect:/login";

        if (title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
            model.addAttribute("error", "标题和内容不能为空");
            model.addAttribute("categories", categoryService.listAll());
            return "publish-article";
        }

        Article article;
        if (id != null) {
            article = articleService.findById(id).orElse(null);
            if (article == null || !article.getAuthor().getUsername().equals(username)) {
                return "redirect:/articleList?error=无权操作";
            }
        } else {
            article = new Article();
            article.setAuthor(user);
            article.setPublishTime(LocalDateTime.now());
        }

        article.setTitle(title);
        article.setContent(content);
        if (categoryId != null) {
            categoryService.findById(categoryId).ifPresent(article::setCategory);
        }

        articleService.save(article);
        String msg = id != null ? "更新成功" : "发表成功";
        try {
            String encodedMsg = URLEncoder.encode(msg, StandardCharsets.UTF_8);
            return "redirect:/articleDetail?id=" + article.getId() + "&msg=" + encodedMsg;
        } catch (Exception e) {
            return "redirect:/articleDetail?id=" + article.getId();
        }
    }

    @PostMapping("/articleManage")
    public String articleManage(@RequestParam String action,
                                @RequestParam Integer id,
                                Authentication auth) {
        String username = auth.getName();

        if ("delete".equals(action)) {
            User user = userService.findByUsername(username).orElse(null);
            if (user == null) return "redirect:/login";
            boolean ok = articleService.deleteByIdAndAuthorId(id, user.getId());
            try {
                String msg = ok ? "文章删除成功" : "删除失败或无权操作";
                String encodedMsg = URLEncoder.encode(msg, StandardCharsets.UTF_8);
                return "redirect:/articleList?msg=" + encodedMsg;
            } catch (Exception e) {
                return "redirect:/articleList";
            }
        }

        return "redirect:/articleList";
    }

    /**
     * 发表评论，需登录且通过验证码校验。
     * 评论成功后将消息存入 session，重定向后通过 articleDetail 取出展示。
     */
    @PostMapping("/comment")
    public String postComment(@RequestParam Integer articleId,
                              @RequestParam String content,
                              @RequestParam String captcha,
                              Authentication auth, HttpSession session) {
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        String redirectUrl = "redirect:/articleDetail?id=" + articleId;

        if (user == null) {
            session.setAttribute("commentError", "请先登录后再评论");
            return redirectUrl;
        }

        if (content == null || content.trim().isEmpty()) {
            session.setAttribute("commentError", "评论内容不能为空");
            return redirectUrl;
        }

        // 验证码校验
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (captcha == null || captcha.trim().isEmpty()) {
            session.setAttribute("commentError", "请输入验证码");
            return redirectUrl;
        }
        if (sessionCaptcha == null || sessionCaptcha.isEmpty()) {
            session.setAttribute("commentError", "验证码已过期，请刷新页面重试");
            return redirectUrl;
        }
        if (!captcha.equalsIgnoreCase(sessionCaptcha)) {
            session.setAttribute("commentError", "验证码错误，请重新输入");
            return redirectUrl;
        }
        session.removeAttribute("captcha");

        Comment comment = new Comment();
        comment.setArticle(articleService.findById(articleId).orElse(null));
        comment.setUser(user);
        comment.setContent(content);
        comment.setCommentTime(LocalDateTime.now());
        commentService.save(comment);

        // 维护文章的评论计数
        articleService.updateCommentCount(articleId, 1);

        session.setAttribute("commentSuccess", "评论发表成功！");
        return redirectUrl;
    }

    /**
     * 文章编辑器图片上传接口（例如 Summernote 等编辑器使用）。
     * 限制 2MB、仅允许图片格式，返回 {success, url} JSON。
     */
    @PostMapping("/uploadArticleImage")
    @ResponseBody
    public Map<String, Object> uploadArticleImage(@RequestParam("image") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Map.of("success", false, "message", "请选择要上传的图片");
            }

            if (file.getSize() > 2 * 1024 * 1024) {
                return Map.of("success", false, "message", "图片大小不能超过2MB");
            }

            String relativePath = fileStorageService.storeArticleImage(file);
            return Map.of("success", true, "url", "/showImage?path=" + relativePath);
        } catch (IllegalArgumentException e) {
            return Map.of("success", false, "message", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("success", false, "message", "上传失败: " + e.getMessage());
        }
    }

    /** 点赞/取消点赞切换接口，返回 { success, liked, count } JSON */
    @PostMapping("/like")
    @ResponseBody
    public Map<String, Object> toggleLike(@RequestParam Integer articleId, Authentication auth) {
        if (auth == null) return Map.of("success", false, "message", "请先登录");

        User user = userService.findByUsername(auth.getName()).orElse(null);
        Article article = articleService.findById(articleId).orElse(null);
        if (user == null || article == null) return Map.of("success", false, "message", "参数错误");

        boolean liked = articleLikeRepository.existsByUserAndArticle(user, article);
        if (liked) {
            articleLikeRepository.deleteByUserAndArticle(user, article);
        } else {
            ArticleLike like = new ArticleLike();
            like.setUser(user);
            like.setArticle(article);
            articleLikeRepository.save(like);
        }

        long count = articleLikeRepository.countByArticle(article);
        return Map.of("success", true, "liked", !liked, "count", count);
    }
}
