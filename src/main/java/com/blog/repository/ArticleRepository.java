package com.blog.repository;

import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 文章数据访问接口。
 * 使用 JOIN FETCH 查询预加载作者信息，避免 N+1 查询问题。
 */
public interface ArticleRepository extends JpaRepository<Article, Integer> {

    Page<Article> findAllByOrderByPublishTimeDesc(Pageable pageable);

    Page<Article> findByCategoryOrderByPublishTimeDesc(Category category, Pageable pageable);

    Page<Article> findByAuthorOrderByPublishTimeDesc(User author, Pageable pageable);

    /** 带作者信息的列表查询，JOIN FETCH 一次性加载 author 字段 */
    @Query("SELECT a FROM Article a JOIN FETCH a.author ORDER BY a.publishTime DESC")
    Page<Article> findAllWithAuthor(Pageable pageable);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.category = :category ORDER BY a.publishTime DESC")
    Page<Article> findByCategoryWithAuthor(@Param("category") Category category, Pageable pageable);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.author = :author ORDER BY a.publishTime DESC")
    Page<Article> findByAuthorWithAuthor(@Param("author") User author, Pageable pageable);

    long countByCategory(Category category);
    long countByAuthor(User author);

    /** 原子递增阅读数，避免并发下的读写竞争 */
    @Modifying
    @Transactional
    @Query("UPDATE Article a SET a.readCount = a.readCount + 1 WHERE a.id = :id")
    void incrementReadCount(@Param("id") Integer id);

    /** delta 可正可负，评论新增时 +1，删除时 -1 */
    @Modifying
    @Transactional
    @Query("UPDATE Article a SET a.commentCount = a.commentCount + :delta WHERE a.id = :id")
    void updateCommentCount(@Param("id") Integer id, @Param("delta") int delta);

    /** 仅允许作者删除自己的文章 */
    @Modifying
    @Transactional
    @Query("DELETE FROM Article a WHERE a.id = :id AND a.author.id = :authorId")
    int deleteByIdAndAuthorId(@Param("id") Integer id, @Param("authorId") Integer authorId);

    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.id = :id")
    Optional<Article> findByIdWithAuthor(@Param("id") Integer id);

    /** 根据标题或内容关键字搜索文章（模糊查询） */
    @Query("SELECT a FROM Article a JOIN FETCH a.author WHERE a.title LIKE %:keyword% OR a.content LIKE %:keyword% ORDER BY a.publishTime DESC")
    Page<Article> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
