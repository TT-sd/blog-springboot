package com.blog.entity;

import com.blog.util.HtmlUtils;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文章实体，映射到 article 表。
 * 关联作者（User）和分类（Category），包含阅读量、评论数、点赞数等统计字段。
 */
@Entity
@Table(name = "article")
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    /** 文章分类，可为空 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    /** 阅读计数，通过 incrementReadCount 原子递增 */
    @Column(name = "read_count")
    private Integer readCount;

    /** 评论计数，由评论增删时通过 updateCommentCount 维护 */
    @Column(name = "comment_count")
    private Integer commentCount;

    /** 点赞计数 */
    @Column(name = "like_count")
    private Integer likeCount;

    /** 级联删除：删除文章时自动删除关联的评论 */
    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>();

    /** 持久化前自动填充发布时间 */
    @PrePersist
    protected void onCreate() {
        if (publishTime == null) publishTime = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    public Integer getReadCount() { return readCount; }
    public void setReadCount(Integer readCount) { this.readCount = readCount; }
    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }
    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }

    public String getAuthorName() {
        return author != null ? author.getUsername() : null;
    }
    public Integer getAuthorId() {
        return author != null ? author.getId() : null;
    }
    public Integer getCategoryId() {
        return category != null ? category.getId() : null;
    }

    /**
     * 获取文章摘要（纯文本，最多 160 字符）
     * @return 摘要文本
     */
    public String getExcerpt() {
        return HtmlUtils.getExcerpt(content, 160);
    }
}
