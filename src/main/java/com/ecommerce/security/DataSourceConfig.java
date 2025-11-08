package com.ecommerce.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

/**
 * 数据库初始化配置类
 * <p>
 * 作用：手动执行 classpath 下的 schema.sql 脚本，构建 Spring Security 所需的 users 和 authorities 表
 * </p>
 * <p>
 * 为什么需要手动初始化？
 * <ul>
 *   <li>H2 内存数据库：每次启动需重建表</li>
 *   <li>PostgreSQL 生产数据库：表已存在时需跳过建表，避免重复错误</li>
 *   <li>spring.sql.init.mode=always 可能跳过执行（表存在时）</li>
 * </ul>
 * </p>
 * <p>
 * 优势：
 * <ul>
 *   <li>每次启动都执行一次，确保开发环境始终可用</li>
 *   <li>配合 CREATE TABLE IF NOT EXISTS 实现幂等操作，生产安全</li>
 *   <li>可扩展：支持添加 data.sql 初始数据脚本</li>
 * </ul>
 * </p>
 */
@Configuration
public class DataSourceConfig {

    /**
     * 注入 Spring Boot 自动配置的数据源
     * <p>
     * 来源：application.yml 中的 spring.datasource 配置
     * 支持 H2、PostgreSQL、MySQL 等
     * </p>
     */
    @Autowired
    private DataSource dataSource;

    /**
     * 创建数据库初始化器 Bean
     * <p>
     * Spring 容器启动时会调用此方法，执行 schema.sql 脚本
     * </p>
     * @return DataSourceInitializer 实例
     */
    @Bean
    public DataSourceInitializer dataSourceInitializer() {
        // 创建初始化器
        DataSourceInitializer initializer = new DataSourceInitializer();
        // 绑定数据源
        initializer.setDataSource(dataSource);
        // 创建脚本执行器
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        // 创建了一个填充器，用于加载schema.sql脚本
        populator.addScript(new ClassPathResource("schema.sql"));
        // 设置执行器
        initializer.setDatabasePopulator(populator);
        return initializer;
    }

}
