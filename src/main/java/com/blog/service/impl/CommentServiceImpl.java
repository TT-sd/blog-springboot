package com.blog.service.impl;

import com.blog.entity.Comment;
import com.blog.repository.CommentRepository;
import com.blog.service.CommentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论服务实现。
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    public CommentServiceImpl(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Override
    @Transactional
    public Comment save(Comment comment) {
        return commentRepository.save(comment);
    }

    @Override
    public Page<Comment> findByArticleId(Integer articleId, Pageable pageable) {
        return commentRepository.findByArticleIdWithUser(articleId, pageable);
    }

    @Override
    public Page<Comment> findAllWithDetails(Pageable pageable) {
        return commentRepository.findAllWithDetails(pageable);
    }

    @Override
    public long count() {
        return commentRepository.count();
    }

    @Override
    public long countByArticleId(Integer articleId) {
        return commentRepository.countByArticleId(articleId);
    }

    @Override
    @Transactional
    public void deleteByArticleId(Integer articleId) {
        commentRepository.deleteByArticleId(articleId);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        commentRepository.deleteById(id);
    }

    @Override
    public java.util.Optional<Comment> findById(Integer id) {
        return commentRepository.findById(id);
    }
}
