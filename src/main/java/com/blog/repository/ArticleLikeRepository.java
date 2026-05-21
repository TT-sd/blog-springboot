package com.blog.repository;

import com.blog.entity.Article;
import com.blog.entity.ArticleLike;
import com.blog.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 点赞数据访问接口。
 */
public interface ArticleLikeRepository extends JpaRepository<ArticleLike, Integer> {

    boolean existsByUserAndArticle(User user, Article article);

    Optional<ArticleLike> findByUserAndArticle(User user, Article article);

    long countByArticle(Article article);

    void deleteByUserAndArticle(User user, Article article);

    /** 删除某篇文章的所有点赞记录（级联清理用） */
    @Modifying
    @Transactional
    @Query("DELETE FROM ArticleLike al WHERE al.article = :article")
    void deleteByArticle(@org.springframework.data.repository.query.Param("article") Article article);
}
