package com.blog.service.impl;

import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.User;
import com.blog.repository.ArticleLikeRepository;
import com.blog.repository.ArticleRepository;
import com.blog.repository.FavoriteRepository;
import com.blog.repository.ReadHistoryRepository;
import com.blog.service.ArticleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 文章服务实现。
 * 删除文章时需要级联清理收藏、阅读历史、点赞等关联数据。
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final FavoriteRepository favoriteRepository;
    private final ReadHistoryRepository readHistoryRepository;
    private final ArticleLikeRepository articleLikeRepository;

    public ArticleServiceImpl(ArticleRepository articleRepository,
                              FavoriteRepository favoriteRepository,
                              ReadHistoryRepository readHistoryRepository,
                              ArticleLikeRepository articleLikeRepository) {
        this.articleRepository = articleRepository;
        this.favoriteRepository = favoriteRepository;
        this.readHistoryRepository = readHistoryRepository;
        this.articleLikeRepository = articleLikeRepository;
    }

    @Override
    public Page<Article> listAll(Pageable pageable) {
        return articleRepository.findAllByOrderByPublishTimeDesc(pageable);
    }

    @Override
    public Page<Article> listAllWithAuthor(Pageable pageable) {
        return articleRepository.findAllWithAuthor(pageable);
    }

    @Override
    public Page<Article> listByCategory(Category category, Pageable pageable) {
        return articleRepository.findByCategoryWithAuthor(category, pageable);
    }

    @Override
    public Page<Article> listByAuthor(User author, Pageable pageable) {
        return articleRepository.findByAuthorWithAuthor(author, pageable);
    }

    @Override
    public Optional<Article> findById(Integer id) {
        return articleRepository.findById(id);
    }

    @Override
    public Optional<Article> findByIdWithAuthor(Integer id) {
        return articleRepository.findByIdWithAuthor(id);
    }

    @Override
    @Transactional
    public Article save(Article article) {
        return articleRepository.save(article);
    }

    @Override
    @Transactional
    public void incrementReadCount(Integer id) {
        articleRepository.incrementReadCount(id);
    }

    @Override
    @Transactional
    public void updateCommentCount(Integer id, int delta) {
        articleRepository.updateCommentCount(id, delta);
    }

    /**
     * 按作者 ID 删除文章，含权限校验和级联清理。
     * authorId 为 null 时跳过所有权检查（管理员操作）。
     */
    @Override
    @Transactional
    public boolean deleteByIdAndAuthorId(Integer id, Integer authorId) {
        Optional<Article> articleOpt = articleRepository.findById(id);
        if (articleOpt.isEmpty()) {
            return false;
        }

        Article article = articleOpt.get();

        if (authorId != null && !article.getAuthor().getId().equals(authorId)) {
            return false;
        }

        try {
            // 级联清理：先删除收藏、阅读历史、点赞，最后删文章
            // 评论由 Article.cascade = ALL 自动级联删除
            favoriteRepository.deleteByArticle(article);
            readHistoryRepository.deleteByArticle(article);
            articleLikeRepository.deleteByArticle(article);
            articleRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        articleRepository.deleteById(id);
    }

    @Override
    public long count() {
        return articleRepository.count();
    }

    @Override
    public long countByCategory(Category category) {
        return articleRepository.countByCategory(category);
    }

    @Override
    public long countByAuthor(User author) {
        return articleRepository.countByAuthor(author);
    }

    @Override
    public Page<Article> searchByKeyword(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Page.empty(pageable);
        }
        return articleRepository.searchByKeyword(keyword.trim(), pageable);
    }
}
