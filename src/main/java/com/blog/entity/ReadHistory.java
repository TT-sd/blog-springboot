package com.blog.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 阅读历史实体，映射到 read_history 表。
 * 每次用户查看文章详情时自动记录一条阅读历史。
 */
@Entity
@Table(name = "read_history")
public class ReadHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    private LocalDateTime readTime;

    /** 持久化前自动填充阅读时间 */
    @PrePersist
    public void prePersist() {
        this.readTime = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
    public LocalDateTime getReadTime() { return readTime; }
    public void setReadTime(LocalDateTime readTime) { this.readTime = readTime; }
}
