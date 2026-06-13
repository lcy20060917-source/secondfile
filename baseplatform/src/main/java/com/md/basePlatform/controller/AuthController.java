package com.md.baseplatform.controller;

import com.md.baseplatform.common.ApiResponse;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口——登录/登出。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** 用户登录，使用 Shiro 进行认证 */
    @PostMapping("/login")
    public ApiResponse<String> login(@RequestParam("username") String username,
                                     @RequestParam("password") String password) {
        Subject subject = SecurityUtils.getSubject();
        subject.login(new UsernamePasswordToken(username, password));
        return ApiResponse.ok("LOGIN_SUCCESS");
    }

    /** 用户登出 */
    @PostMapping("/logout")
    public ApiResponse<String> logout() {
        SecurityUtils.getSubject().logout();
        return ApiResponse.ok("LOGOUT_SUCCESS");
    }
}
