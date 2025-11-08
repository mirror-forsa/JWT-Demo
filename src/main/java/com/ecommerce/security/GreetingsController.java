package com.ecommerce.security;


import com.ecommerce.security.jwt.JwtUtils;
import com.ecommerce.security.jwt.LoginRequest;
import com.ecommerce.security.jwt.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class GreetingsController {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AuthenticationManager authenticationManager;

    @GetMapping("hello")
    public String sayHello() {
        return "Hello World";
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user1")
    public String userEndpoint() {
        return "Hello, User1!";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String adminEndpoint() {
        return "Hello, Admin!";
    }

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest ) {
        // 创建了身份认证对象
        Authentication authentication;
        // 尝试使用Spring Security 进行身份验证
        try {
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken
                            (loginRequest.getUsername(), loginRequest.getPassword())); // 用户输入的姓名和密码

            // 认证成功，authentication 包含用户信息，权限等
        } catch (AuthenticationException exception) {
            // 认证失败，用户名或密码错误，账号禁用
            Map<String, Object> map = new HashMap<>();
            map.put("message", exception.getMessage()); // "用户名或密码错误"可自定义友好提示
            map.put("status", false);

            // 返回 401 Unauthorized (认证失败)
            return new ResponseEntity<Object>(map, HttpStatus.UNAUTHORIZED);
        }

        // 认证成功：将认证信息存入SecurityContext (当前线程用户上下文)
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 从认证对象中提取 UserDetails (包括用户名，密码，权限)
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // 生成 JWT Token (无状态登录凭证)
        String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

        // 提取用户角色列表
        List<String> roles = userDetails.getAuthorities().stream()
                //.map(item -> item.getAuthority())
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // 构造登录成功响应体
        LoginResponse response = new LoginResponse(userDetails.
                getUsername(), roles, jwtToken);

        return ResponseEntity.ok(response);
    }

    // 获取用户的个人信息
    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Map<String, Object> profile = new HashMap<>();
        profile.put("username", userDetails.getUsername());
        profile.put("roles", userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList())
        );
        profile.put("message", "This is user-specific content form backend");
        return ResponseEntity.ok(profile);
    }
}
