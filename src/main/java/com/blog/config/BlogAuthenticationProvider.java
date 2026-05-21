package com.blog.config;

import com.blog.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 自定义认证提供器。
 * 认证成功时自动将数据库中的旧密码（明文/非BCrypt）迁移至 BCrypt 编码，
 * 实现无缝密码升级，无需用户额外操作。
 */
@Component
public class BlogAuthenticationProvider extends DaoAuthenticationProvider {

    private final UserRepository userRepository;

    public BlogAuthenticationProvider(UserDetailsService userDetailsService,
                                      PasswordEncoder passwordEncoder,
                                      UserRepository userRepository) {
        this.userRepository = userRepository;
        setUserDetailsService(userDetailsService);
        setPasswordEncoder(passwordEncoder);
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String presentedPassword = authentication.getCredentials().toString();

        UserDetails userDetails = getUserDetailsService().loadUserByUsername(username);
        String storedPassword = userDetails.getPassword();

        MigrationPasswordEncoder encoder = (MigrationPasswordEncoder) getPasswordEncoder();

        if (!encoder.matches(presentedPassword, storedPassword)) {
            throw new BadCredentialsException("用户名或密码错误");
        }

        // 如果密码还是旧格式（非 BCrypt），自动升级为 BCrypt 后写回数据库
        if (encoder.upgradeEncoding(storedPassword)) {
            userRepository.findByUsername(username).ifPresent(user -> {
                user.setPassword(encoder.migrate(presentedPassword));
                userRepository.save(user);
            });
        }

        UsernamePasswordAuthenticationToken result = new UsernamePasswordAuthenticationToken(
                userDetails, presentedPassword, userDetails.getAuthorities());
        result.setDetails(authentication.getDetails());
        return result;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
