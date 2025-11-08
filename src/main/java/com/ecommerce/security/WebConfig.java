package com.ecommerce.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 标记这个类是一个配置类，Spring Boot 会自动扫描并加载它
@Configuration

// 实现WebMvcConfigurer接口
public class WebConfig implements WebMvcConfigurer {

    // 标记bean,这个方法返回对象会交给Spring容器管理
    @Bean
    // 返回一个WebMvc对象，用于配置CORS
    public WebMvcConfigurer corsConfigurer() {
        // 匿名内部类，创建一个新的WebMvcConfigurer，并重写其方法
        return new WebMvcConfigurer() {
          @Override
          // 表示这个方法覆盖了父接口（WebMvcConfigurer）中的同名方法
          public void addCorsMappings(CorsRegistry registry) {

              registry.addMapping("/**")
                      .allowedOrigins("http://localhost:3000")
                      .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                      .allowedHeaders("*")
                      .allowCredentials(true);
          }
        };
    }
}
