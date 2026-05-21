package com.blog.service;

import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ArticleService {
    Page<Article> listAll(Pageable pageable);
    Page<Article> listAllWithAuthor(Pageable pageable);
    Page<Article> listByCategory(Category category, Pageable pageable);
    Page<Article> listByAuthor(User author, Pageable pageable);
    Optional<Article> findById(Integer id);
    Optional<Article> findByIdWithAuthor(Integer id);
    Article save(Article article);
    void incrementReadCount(Integer id);
    void updateCommentCount(Integer id, int delta);
    boolean deleteByIdAndAuthorId(Integer id, Integer authorId);
    void deleteById(Integer id);
    long count();
    long countByCategory(Category category);
    long countByAuthor(User author);
    Page<Article> searchByKeyword(String keyword, Pageable pageable);
}
