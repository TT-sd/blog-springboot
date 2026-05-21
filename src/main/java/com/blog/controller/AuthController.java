package com.blog.controller;

import com.blog.service.CaptchaService;
import com.blog.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

/**
 * 认证控制器。
 * 处理登录、注册、验证码生成和用户名查重。
 * 登录使用自定义 POST /login 而非 Spring Security 默认表单，
 * 认证成功后手动将 SecurityContext 持久化到 Session。
 */
@Controller
public class AuthController {

    private final UserService userService;
    private final CaptchaService captchaService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserService userService, CaptchaService captchaService,
                          AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.captchaService = captchaService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/login")
    public String loginPage(Model model,
                            @RequestParam(value = "msg", required = false) String msg) {
        if (msg != null) model.addAttribute("msg", msg);
        return "login";
    }

    /** 登录成功后需要手动持久化 SecurityContext 到 HTTP Session */
    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    /**
     * 登录处理：先验证验证码，再通过 AuthenticationManager 认证。
     * 认证成功后手动将 SecurityContext 写入 Session 以在后续请求中保持登录状态。
     */
    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam String captcha,
                          HttpSession session, Model model,
                          HttpServletRequest request, HttpServletResponse response) {

        String sessionCaptcha = (String) session.getAttribute("captcha");

        if (captcha == null || captcha.trim().isEmpty()) {
            model.addAttribute("error", "请输入验证码");
            return "login";
        }
        if (sessionCaptcha == null || sessionCaptcha.isEmpty()) {
            model.addAttribute("error", "验证码已过期，请刷新页面重试");
            return "login";
        }
        if (!captcha.equalsIgnoreCase(sessionCaptcha)) {
            model.addAttribute("error", "验证码错误，请重新输入");
            return "login";
        }
        // 验证通过后移除 session 中的验证码，防止重复使用
        session.removeAttribute("captcha");

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(auth);
            SecurityContextHolder.setContext(securityContext);
            securityContextRepository.saveContext(securityContext, request, response);
            return "redirect:/";
        } catch (AuthenticationException e) {
            model.addAttribute("error", "用户名或密码错误，请重新登录");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam(required = false) String email,
                             Model model) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            model.addAttribute("error", "用户名和密码不能为空");
            return "register";
        }
        if (userService.existsByUsername(username)) {
            model.addAttribute("error", "用户名已存在");
            return "register";
        }
        try {
            userService.register(username, password, email);
            return "redirect:/login?msg=注册成功，请登录";
        } catch (Exception e) {
            model.addAttribute("error", "注册失败，请稍后重试");
            return "register";
        }
    }

    /** 生成验证码图片并存入 Session，设置 no-cache 防止浏览器缓存 */
    @GetMapping("/captcha")
    public void captcha(HttpSession session, HttpServletResponse response) throws IOException {
        String captcha = captchaService.generateCaptcha();
        session.setAttribute("captcha", captcha);

        response.setContentType("image/jpeg");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        captchaService.writeCaptchaImage(captcha, response.getOutputStream());
    }

    /** Ajax 用户名查重接口，返回 JSON：{ exists, message } */
    @GetMapping("/checkUsername")
    @ResponseBody
    public Map<String, Object> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return Map.of(
                "exists", exists,
                "message", exists ? "用户名已被占用" : "用户名可用"
        );
    }
}
