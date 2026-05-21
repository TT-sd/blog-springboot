package com.blog.repository;

import com.blog.entity.ReadHistory;
import com.blog.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

/**
 * 阅读历史数据访问接口。
 */
public interface ReadHistoryRepository extends JpaRepository<ReadHistory, Integer> {

    Page<ReadHistory> findByUserOrderByReadTimeDesc(User user, Pageable pageable);

    /** 带文章详情的阅读历史，用于首页展示最近阅读 */
    @Query("SELECT rh FROM ReadHistory rh JOIN FETCH rh.article WHERE rh.user = :user ORDER BY rh.readTime DESC")
    Page<ReadHistory> findByUserWithArticleOrderByReadTimeDesc(@org.springframework.data.repository.query.Param("user") User user, Pageable pageable);

    /** 删除某篇文章的所有阅读记录（级联清理用） */
    @Modifying
    @Transactional
    void deleteByArticle(com.blog.entity.Article article);
}
