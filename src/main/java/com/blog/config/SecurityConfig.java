package com.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 安全配置。
 * 使用自定义 BlogAuthenticationProvider 进行认证，禁用表单登录和 CSRF。
 * 静态资源和文章展示页无需登录，/admin/** 需要 ROLE_ADMIN 权限。
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final BlogAuthenticationProvider authProvider;

    public SecurityConfig(BlogAuthenticationProvider authProvider) {
        this.authProvider = authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);
        builder.authenticationProvider(authProvider);
        return builder.build();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index", "/login", "/register", "/captcha", "/checkUsername",
                        "/css/**", "/js/**", "/images/**",
                        "/showImage", "/download",
                        "/articleList", "/articleDetail",
                        "/uploads/**", "/like").permitAll()
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                .anyRequest().authenticated()
            )
            // 使用自定义 POST /login 登录，禁用 Spring Security 默认表单
            .formLogin(form -> form.disable())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .permitAll()
            )
            // CSRF 已禁用，登录等操作通过自定义验证码机制防护
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) ->
                    response.sendRedirect("/login"))
            )
            .authenticationProvider(authProvider);

        return http.build();
    }
}
