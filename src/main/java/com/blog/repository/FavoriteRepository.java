package com.blog.repository;

import com.blog.entity.Article;
import com.blog.entity.Favorite;
import com.blog.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 收藏数据访问接口。
 */
public interface FavoriteRepository extends JpaRepository<Favorite, Integer> {

    Page<Favorite> findByUserOrderByFavoriteTimeDesc(User user, Pageable pageable);

    /** 带文章详情的收藏列表，用于收藏页面展示 */
    @Query("SELECT f FROM Favorite f JOIN FETCH f.article WHERE f.user = :user ORDER BY f.favoriteTime DESC")
    Page<Favorite> findByUserWithArticleOrderByFavoriteTimeDesc(@org.springframework.data.repository.query.Param("user") User user, Pageable pageable);

    Optional<Favorite> findByUserAndArticle(User user, Article article);

    boolean existsByUserAndArticle(User user, Article article);

    void deleteByUserAndArticle(User user, Article article);

    /** 删除某篇文章的所有收藏记录（级联清理用） */
    @Modifying
    @Transactional
    void deleteByArticle(Article article);

    long countByUser(User user);
}
