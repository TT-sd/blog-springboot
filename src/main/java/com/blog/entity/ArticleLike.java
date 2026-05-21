package com.blog.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 点赞实体，映射到 article_like 表。
 * 通过唯一约束保证每个用户对每篇文章只能点赞一次，取消点赞则删除记录。
 */
@Entity
@Table(name = "article_like", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "article_id"}))
public class ArticleLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    private LocalDateTime likeTime;

    /** 持久化前自动填充点赞时间 */
    @PrePersist
    public void prePersist() {
        this.likeTime = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
    public LocalDateTime getLikeTime() { return likeTime; }
    public void setLikeTime(LocalDateTime likeTime) { this.likeTime = likeTime; }
}
