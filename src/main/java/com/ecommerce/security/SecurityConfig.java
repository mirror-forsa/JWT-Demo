package com.ecommerce.security;


import com.ecommerce.security.jwt.AuthEntryPointJwt;
import com.ecommerce.security.jwt.AuthTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.sql.DataSource;



@Configuration
@EnableWebSecurity          // 启用 Spring Security Web 安全支持
@EnableMethodSecurity       // 启用 @PreAuthorize、@Secured 等方法级安全注解
public class SecurityConfig {

    @Autowired
    // 数据源：用于 JdbcUserDetailsManager 读取用户
    DataSource dataSource;

    // 认证失败处理器：返回 401 JSON 错误
    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    /**
     * 注册 JWT 认证过滤器
     * <p>
     * 作用：拦截每个请求，验证 Authorization: Bearer <token>
     * </p>
     */
    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }


    /**
     * 配置 Spring Security 过滤器链
     * <p>
     * 核心安全策略：
     * - 关闭 CSRF（前后端分离）
     * - 无状态会话（JWT）
     * - H2 Console 放行
     * - 登录接口放行
     * - 其他接口需认证
     * </p>
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        // 授权规则
        http.authorizeHttpRequests(authorizeRequests ->
        authorizeRequests.requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/signin").permitAll()
                .requestMatchers("/profile").permitAll()
                .requestMatchers("/api/public/**").permitAll()
//                .requestMatchers("/admin/**").hasRole("ADMIN")
//                .requestMatchers("/user/**").hasRole("USER")
                .anyRequest().authenticated());

        // 会话管理：无状态（JWT 不依赖Session）
        http.sessionManagement(
                session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS)
        );

        // 异常处理：未登录Token无效   触发AuthEntryPointJwt
        http.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler));

        // 安全头配置:允许H2 Console 在iframe中显示
        http.headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions
                        .sameOrigin()
                )

        );

        // 关闭CSRF(前后端分离API不需要)
        http.csrf(csrf -> csrf.disable());

        // 注册JWT过滤器，在用户名和密码过滤器之前执行
        http.addFilterBefore(authenticationJwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 用户认证服务：基于 JDBC 从数据库加载用户信息
     * <p>
     * 返回 JdbcUserDetailsManager 实例，支持动态增删改查用户
     * </p>
     */
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    /**
     * 初始化默认用户（仅在首次启动时执行）
     * <p>
     * 使用 CommandLineRunner 确保在 Spring 容器启动完成后执行
     * 避免重复插入：先检查用户是否存在
     * </p>
     */
    @Bean
    public CommandLineRunner InitData(UserDetailsService userDetailsService) {
        return args -> {
            JdbcUserDetailsManager manager = (JdbcUserDetailsManager) userDetailsService;
            // 可能造成用户重复插入，但先测试
            JdbcUserDetailsManager userDetailsManager = new
                    JdbcUserDetailsManager(dataSource);

            if (!manager.userExists("user")) {
                UserDetails user1 = User.withUsername("alex")
                        .password(passwordEncoder().encode("123"))
                        .roles("USER")
                        .build();
                userDetailsManager.createUser(user1);
            }

            if (!manager.userExists("user")) {
                UserDetails user1 = User.withUsername("user1")
                        .password(passwordEncoder().encode("password1"))
                        .roles("USER")
                        .build();
                userDetailsManager.createUser(user1);
            }

            if (!manager.userExists("admin")) {
                UserDetails admin = User.withUsername("admin")
                        .password(passwordEncoder().encode("adminPass"))
                        .roles("ADMIN")
                        .build();

                userDetailsManager.createUser(admin);
            }

        };
    }

    /**
     * 密码加密器
     * <p>
     * 使用 BCrypt 强哈希算法，安全且支持盐值
     * </p>
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 暴露 AuthenticationManager 作为 Bean
     * <p>
     * 登录接口需要注入此对象进行用户名密码认证
     * </p>
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration builder)
            throws Exception {
        return builder.getAuthenticationManager();
    }
}
