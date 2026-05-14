package com.example.optical.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import com.example.optical.dto.LoginDTO;
import com.example.optical.dto.RegisterDTO;
import com.example.optical.entity.Employee;
import com.example.optical.service.EmployeeService;
import com.example.optical.utils.IdUtil;
import com.example.optical.utils.RedisUtil;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final EmployeeService employeeService;
    private final RedisUtil redisUtil;

    @Value("${optical.login.token-name:OPTICAL_TOKEN}")
    private String tokenName;

    @Value("${optical.login.expire-seconds:7200}")
    private long loginExpireSeconds;

    @Value("${optical.redis.captcha-expire-seconds:300}")
    private long captchaExpireSeconds;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/captcha")
    public void captcha(@RequestParam("captchaId") String captchaId, HttpServletResponse response) throws IOException {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(150, 44, 4, 18);
        captcha.setGenerator(new RandomGenerator("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789", 4));
        captcha.createCode();
        redisUtil.set("captcha:login:" + captchaId, captcha.getCode(), captchaExpireSeconds);
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        try (ServletOutputStream outputStream = response.getOutputStream()) {
            captcha.write(outputStream);
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterDTO registerDTO, RedirectAttributes redirectAttributes) {
        try {
            employeeService.register(registerDTO);
            redirectAttributes.addFlashAttribute("success", "注册成功，请使用新账号登录");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginDTO loginDTO,
                        HttpServletResponse response,
                        RedirectAttributes redirectAttributes) {
        String captchaKey = "captcha:login:" + loginDTO.getCaptchaId();
        Object cachedCaptcha = redisUtil.get(captchaKey);
        redisUtil.delete(captchaKey);
        String inputCaptcha = normalizeCaptcha(loginDTO.getCaptcha());
        String redisCaptcha = normalizeCaptcha(cachedCaptcha == null ? null : cachedCaptcha.toString());
        if (!StringUtils.hasText(inputCaptcha) || !inputCaptcha.equalsIgnoreCase(redisCaptcha)) {
            redirectAttributes.addFlashAttribute("error", "验证码错误或已过期");
            return "redirect:/login";
        }

        try {
            Employee employee = employeeService.login(loginDTO);
            String token = IdUtil.simpleUuid();
            redisUtil.set("login:token:" + token, employee, loginExpireSeconds);

            Cookie cookie = new Cookie(tokenName, token);
            cookie.setPath("/");
            cookie.setMaxAge((int) loginExpireSeconds);
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
            return "redirect:/index";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (tokenName.equals(cookie.getName())) {
                    redisUtil.delete("login:token:" + cookie.getValue());
                    cookie.setPath("/");
                    cookie.setMaxAge(0);
                    response.addCookie(cookie);
                    break;
                }
            }
        }
        return "redirect:/login";
    }

    private String normalizeCaptcha(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "").replace(" ", "").trim();
    }
}
