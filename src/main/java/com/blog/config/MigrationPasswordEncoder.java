package com.blog.config;

import com.blog.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码迁移编码器。
 * 新密码使用 BCrypt 编码；验证时同时支持 BCrypt（$2a$ 前缀）和旧版明文密码。
 * 明文密码验证通过后，由调用方（BlogAuthenticationProvider）负责调用 migrate() 升级。
 */
public class MigrationPasswordEncoder implements PasswordEncoder {

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    private UserRepository userRepository;

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public String encode(CharSequence rawPassword) {
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword == null) return false;

        // BCrypt 密文以 $2a$ 开头
        if (encodedPassword.startsWith("$2a$")) {
            return bcrypt.matches(rawPassword, encodedPassword);
        }

        // 旧版明文密码：直接比较
        return encodedPassword.equals(rawPassword.toString());
    }

    /** 判断密码是否为旧格式，需要升级 */
    public boolean upgradeEncoding(String encodedPassword) {
        return encodedPassword != null && !encodedPassword.startsWith("$2a$");
    }

    /** 将密码升级为 BCrypt 编码 */
    public String migrate(String rawPassword) {
        return bcrypt.encode(rawPassword);
    }
}
