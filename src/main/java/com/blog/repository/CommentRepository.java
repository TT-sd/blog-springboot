package com.blog.repository;

import com.blog.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论数据访问接口。
 */
public interface CommentRepository extends JpaRepository<Comment, Integer> {

    /** 查询某篇文章的评论列表，同时预加载评论用户信息 */
    @Query("SELECT c FROM Comment c JOIN FETCH c.user WHERE c.article.id = :articleId ORDER BY c.commentTime DESC")
    Page<Comment> findByArticleIdWithUser(@Param("articleId") Integer articleId, Pageable pageable);

    /** 后台管理用：预加载用户和文章信息 */
    @Query("SELECT c FROM Comment c JOIN FETCH c.user JOIN FETCH c.article ORDER BY c.commentTime DESC")
    Page<Comment> findAllWithDetails(Pageable pageable);

    @Query("SELECT COUNT(c) FROM Comment c WHERE c.article.id = :articleId")
    long countByArticleId(@Param("articleId") Integer articleId);

    /** 删除某篇文章下的所有评论 */
    @Modifying
    @Transactional
    @Query("DELETE FROM Comment c WHERE c.article.id = :articleId")
    void deleteByArticleId(@Param("articleId") Integer articleId);
}
