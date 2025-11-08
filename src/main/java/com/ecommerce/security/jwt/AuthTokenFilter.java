package com.ecommerce.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    //自动注入一个“查用户”的服务，用来根据用户名从数据库加载用户的完整信息（密码、角色等）
    @Autowired
    private UserDetailsService userDetailsService;

    // 这是一个记录器，不强制写
    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        // URI 就是网页或接口的“地址”，告诉程序“去哪里找东西”。
        logger.debug("AuthTokenFilter called for URI: {} " , request.getRequestURI());

        try {
            // 1. 从请求头提取 JWT Token
            String jwt = parseJwt(request);
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {

                // 2. 从 Token 解析用户名
                String username = jwtUtils.getUserNameFromToken(jwt);

                // 3. 加载用户完整信息
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 4. 创建认证对象（无凭证，因为 JWT 已验证）
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());

                logger.debug("Roles from JWT: " + userDetails.getAuthorities());

                // 5. 设置请求详情（IP、SessionId 等）
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. 设置到 Security 上下文 → 自动授权
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}" , e, e);
        }

        // 7. 继续过滤器链
        filterChain.doFilter(request, response);
    }

    // 从 Header 提取 JWT（复用 JwtUtils 或独立实现）
    private String parseJwt(HttpServletRequest request) {
        String jwt = jwtUtils.getJwtFromHeader(request);
        logger.debug("AuthTokenFilter.java: {}" , jwt);
        return jwt;
    }
}