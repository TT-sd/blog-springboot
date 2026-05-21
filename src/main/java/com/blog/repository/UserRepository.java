package com.blog.repository;

import com.blog.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户数据访问接口。
 */
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    /** 通过 JPQL 更新角色，绕过 JPA 脏检查以提升性能 */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.role = :role WHERE u.username = :username")
    int updateRole(@Param("username") String username, @Param("role") String role);
}
