package com.blog.service;

import com.blog.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {
    Comment save(Comment comment);
    Page<Comment> findByArticleId(Integer articleId, Pageable pageable);
    Page<Comment> findAllWithDetails(Pageable pageable);
    long count();
    long countByArticleId(Integer articleId);
    void deleteByArticleId(Integer articleId);
    void deleteById(Integer id);
    java.util.Optional<Comment> findById(Integer id);
}
