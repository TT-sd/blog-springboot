package com.blog.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户实体，映射到 user 表。
 * 与 Article、Comment 为一对多关系，级联操作由 Article/Comment 端管理。
 */
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** 用户名，全局唯一 */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 加密后的密码（BCrypt 或旧版明文，登录时通过 MigrationPasswordEncoder 自动迁移） */
    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 100)
    private String email;

    /** 头像相对路径，默认 /uploads/avatars/default.png */
    @Column(length = 255)
    private String avatar;

    @Column(name = "register_time")
    private LocalDateTime registerTime;

    /** 角色：admin 或 user */
    @Column(length = 20)
    private String role;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Article> articles = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>();

    public boolean isAdmin() {
        return "admin".equals(role);
    }

    /** 持久化前自动填充注册时间、默认角色和默认头像 */
    @PrePersist
    protected void onCreate() {
        if (registerTime == null) registerTime = LocalDateTime.now();
        if (role == null) role = "user";
        if (avatar == null) avatar = "/uploads/avatars/default.png";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public LocalDateTime getRegisterTime() { return registerTime; }
    public void setRegisterTime(LocalDateTime registerTime) { this.registerTime = registerTime; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public List<Article> getArticles() { return articles; }
    public void setArticles(List<Article> articles) { this.articles = articles; }
    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }
}
