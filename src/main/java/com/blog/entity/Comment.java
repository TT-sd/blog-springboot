package com.blog.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 评论实体，映射到 comment 表。
 * 关联所属文章（Article）和评论用户（User），两者均不能为空。
 */
@Entity
@Table(name = "comment")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "comment_time")
    private LocalDateTime commentTime;

    /** 持久化前自动填充评论时间 */
    @PrePersist
    protected void onCreate() {
        if (commentTime == null) commentTime = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCommentTime() { return commentTime; }
    public void setCommentTime(LocalDateTime commentTime) { this.commentTime = commentTime; }

    public String getUsername() { return user != null ? user.getUsername() : null; }
    public String getArticleTitle() { return article != null ? article.getTitle() : null; }
    public Integer getArticleId() { return article != null ? article.getId() : null; }
    public Integer getUserId() { return user != null ? user.getId() : null; }
}
