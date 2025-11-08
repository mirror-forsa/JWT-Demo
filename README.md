### Spring Security



### 第一次添加Spring Security 依赖

通过Maven创建了新的项目：这里添加了两个依赖：`Spring Web `和 `Spring Security`



简单说明下：

##### 什么是Spring Security?

Spring Security 是 Spring 框架的一个安全模块，用于 Java 应用程序的**认证（Authentication）**和**授权（Authorization）**。

它提供：

- 用户登录验证（用户名/密码、`OAuth2、JWT` 等）
- 访问控制（URL、方法级权限）
- 防护` CSRF、XSS`、会话管理等常见安全威胁



设计一个简单的demo

控制：

```java
@RestController
public class GreetingsController {

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello World";
    }
}
```

运行结果：

<img width="494" height="375" alt="image" src="https://github.com/user-attachments/assets/aed30cdd-c5d7-413c-a9db-4f4ca175c86e" />


解释说明：

当我们添加`Spring Security`依赖后，当我们定向到`/hello`这个路径地址，`Spring Security`会强制将页面定向到`login`界面









### Understanding the Default Behaviour



##### 核心的五点内容：

1. **默认安全配置激活**：添加 Spring Security 依赖后，Spring Boot 应用会自动启用默认安全配置，无需额外设置，所有 URL 路径都会被保护。
2. **表单登录机制**：默认使用基于表单的认证方式，当访问受保护资源时，会重定向到登录页面（/login），要求输入用户名和密码。
3. **默认用户凭证**：系统自动生成一个默认用户，用户名固定为 "user"，密码为随机生成的字符串，并在应用启动时的控制台日志中打印出来。
4. **认证成功后的行为**：使用默认凭证成功登录后，用户可以访问应用资源；如果凭证错误，会返回错误消息并允许重试。
5. **会话管理和登出**：默认启用会话跟踪，登录后生成会话 ID；提供默认登出端点（/logout），登出后会重定向回登录页并销毁会话。



#### For example:

<img width="1201" height="341" alt="image" src="https://github.com/user-attachments/assets/6cd0a81e-1de5-4079-b3ed-84d3ee5e0158" />


我们可以在终端中获取用户的信息和密码（密码在每次运行程序会刷新）

<img width="1184" height="144" alt="image" src="https://github.com/user-attachments/assets/cedcb25a-73f5-4149-8371-91c0968b2148" />




右侧的Network可以形成对应的表单功能：

<img width="1201" height="494" alt="image" src="https://github.com/user-attachments/assets/8eed3fc0-ec2f-48d4-86fb-e76e67a7c681" />


这里`login`的`302`表示你原来的路径被重定向了，而hello页面是正常的`200`



在生产实际开发测试的时候：我们不希望随时使用新的密码、

自定义密码配置：

```properties
spring.security.user.name=admin
spring.security.user.password=123456
```





### Writing Your Own Security Filter

填写自定义安全设置，自定义过滤层

我们可以查找源代码：file name 

```
SpringBootSecurityConfiguration.java
```

这个文件配置了对应的默认的配置

<img width="1201" height="543" alt="image" src="https://github.com/user-attachments/assets/0d8c0035-993e-43b1-b3b9-77a2c819988e" />


也会有详细的使用说明：



我们需要做的是复制配置自定义模板到：

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Order(SecurityProperties.BASIC_AUTH_ORDER)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        
        http.authorizeHttpRequests((requests) -> requests.anyRequest().authenticated());
        http.formLogin(withDefaults());
        http.httpBasic(withDefaults());
        return http.build();
        
    }

}
```

注意需要加入这两个注解：



##### 详细说明作用：

```
@Configuration
```

**作用**： 标记这个类是一个 **Spring 配置类**。 Spring 启动时会扫描并加载这个类，注册其中的 @Bean。

```
@EnableWebSecurity
```

**作用**： **启用 Spring Security 的 Web 安全支持**。

- 自动注册一系列安全过滤器（如 UsernamePasswordAuthenticationFilter）
- 启用 @PreAuthorize 等注解（如果你用了 Spring Boot）
- 允许你自定义 SecurityFilterChain

> 没有这行，SecurityFilterChain 不会生效！



| 代码                            | 作用                       |
| ------------------------------- | -------------------------- |
| `@Order(...)`                   | 设置执行顺序（默认 100）   |
| `SecurityFilterChain ...`       | 定义安全规则入口           |
| `.anyRequest().authenticated()` | **所有请求都要登录**       |
| `.formLogin(withDefaults())`    | 启用默认表单登录（/login） |
| `.httpBasic(withDefaults())`    | 启用 Basic 弹窗登录        |
| `return http.build();`          | 构建并返回配置             |



##### 运行结果：

**很重要，需要重启你的浏览器**

你需要测试的是：

​	1.登录是否可以正常访问

​	2.是否可以正常登出

​	3.查看相应信息

<img width="1182" height="261" alt="image" src="https://github.com/user-attachments/assets/1f900681-0848-41ef-a14f-c5dbf7e1a911" />


##### 附件：

如果没有请设置maven

在setting中保证

<img width="1208" height="342" alt="image" src="https://github.com/user-attachments/assets/25876209-63c3-40a6-8356-1258e3508fc2" />


然后重构maven



### Form Based vs Basic Auth

##### 对比信息：

| 项目            | **Form-Based Authentication**       | **Basic Auth**                           |
| --------------- | ----------------------------------- | ---------------------------------------- |
| **登录方式**    | 用户在 **HTML 表单** 输入用户名密码 | 浏览器 **弹出原生对话框** 或 Header 发送 |
| **URL**         | `POST /login`（可自定义）           | 无固定 URL，直接在请求头                 |
| **认证头**      | `username` / `password` 参数        | `Authorization: Basic base64(user:pass)` |
| **用户体验**    | 网页友好、可美化                    | 丑陋弹窗、不适合普通用户                 |
| **适用场景**    | **Web 应用**（前端页面）            | **API、Postman、curl、微服务**           |
| **会话管理**    | 支持 Cookie + Session               | 默认无状态（每次请求带凭证）             |
| **安全性**      | 支持 CSRF 防护                      | 需 HTTPS 否则密码明文                    |
| **Spring 配置** | `http.formLogin(...)`               | `http.httpBasic(...)`                    |
| **默认登录页**  | `/login`（自动生成或自定义）        | 无页面                                   |



##### 代码对比：

```
// Form-Based（推荐网页）
http.formLogin(withDefaults());

// Basic Auth（推荐 API）
http.httpBasic(withDefaults());
```



##### 使用场景：

| 场景                   | 推荐                          |
| ---------------------- | ----------------------------- |
| 普通网站、后台管理系统 | Form-Based                    |
| REST API、微服务间调用 | Basic Auth                    |
| 移动端 App 登录        | Form-Based（返回 JSON）或 JWT |
| 调试工具（Postman）    | Basic Auth                    |



> **Cookie 是「会话凭证的载体」——登录成功后，服务器发一个 JSESSIONID Cookie 给浏览器，之后每次请求都带上它，Spring Security 就知道「你已经登录了」。**





### Making Basic Authentication Stateless

[01:00:12](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=3612s)

```java
      http.sessionManagement(session
                -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
```

「彻底禁用 Session + Cookie」——每次请求都必须自带完整认证信息（如 JWT、Basic Auth），服务器不记住你。



##### 效果展示：

| 项目          | 之前（默认）         | 之后（STATELESS）             |
| ------------- | -------------------- | ----------------------------- |
| **Cookie**    | 有 `JSESSIONID`      | **无任何 Cookie**             |
| **会话存储**  | 服务器内存/Redis     | **无会话**                    |
| **认证方式**  | 登录一次 → 靠 Cookie | **每次请求带 Token**          |
| **登出**      | `/logout` 失效会话   | **无需登出**（删 Token 即可） |
| **CSRF 防护** | 需要                 | **自动关闭**（无 Session）    |



##### 实际应用：

| 场景                         | 是否用 `STATELESS` | 推荐认证方式               |
| ---------------------------- | ------------------ | -------------------------- |
| 传统后台管理系统（表单登录） | 否                 | `IF_REQUIRED` + Form Login |
| **RESTful API / 微服务**     | 是                 | **JWT + Bearer Token**     |
| **移动端 App 登录**          | 是                 | JWT / OAuth2               |
| **前后端分离（React/Vue）**  | 是                 | JWT                        |
| **高并发、无状态架构**       | 是                 | JWT + Redis 存黑名单       |
| **需要防 CSRF**              | 否                 | 保留 Session               |



##### 为什么**禁用 Session + JSESSIONID Cookie”**？

**禁用 Session + JSESSIONID Cookie”，**

**因为在 现代无状态 API 架构 中，用 Cookie 存会话 = 落后、有隐患、不适合扩展**



###### 与传统对比：

| 问题                     | 传统 Session（JSESSIONID）                   | 无状态（STATELESS + JWT）     |
| ------------------------ | -------------------------------------------- | ----------------------------- |
| **1. 服务器有状态**      | 必须在内存/Redis 存会话                      | **无状态，服务器不记你**      |
| **2. 水平扩展困难**      | 多台服务器需共享 Session（粘性会话或 Redis） | **任意服务器都能验证 JWT**    |
| **3. 移动端/App 不友好** | App 不好处理 Cookie                          | **用 Header 传 Token 更简单** |
| **4. CSRF 攻击风险**     | 自动携带 Cookie，易被 CSRF                   | **无 Cookie = 无 CSRF**       |
| **5. 登出复杂**          | 需服务器销毁 Session                         | **客户端删 Token 即可**       |
| **6. 微服务不兼容**      | 跨服务需传递 Session                         | **JWT 自包含，所有服务可验**  |



###### 什么时候使用？

| 场景                           | 原因                           |
| ------------------------------ | ------------------------------ |
| 传统 SSR 网站（Thymeleaf/JSP） | 依赖服务端渲染 + Session       |
| 需要 CSRF 防护 + 表单提交      | Spring Security 默认用 Session |
| 银行/政府系统（合规要求）      | 要求有状态会话审计             |



###### 总结：

该操作属于：**升级认证方式**

**生产做` API`？必须 STATELESS！** 

**做传统网页？保留 Session！**





### Working with Postman

[01:03:09](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=3789s) 

问题核心：你如何通过来自Postman的身份验证信息

##### 问题描述：

当我们使用postman验证时候，会出现401的错误：

<img width="707" height="519" alt="image" src="https://github.com/user-attachments/assets/838e0ec4-1e77-4d35-adac-047b05001ee0" />


在看到的是 **Postman 发送请求 → 401 Unauthorized**，说明：

> **Spring Security 已经成功拦截请求，要求认证，但你没有提供任何凭证！**

回顾下上节的配置内容：

| 配置                           | 含义                            |
| ------------------------------ | ------------------------------- |
| `anyRequest().authenticated()` | **所有请求都要认证**            |
| `httpBasic()`                  | **只接受 Basic Auth 认证**      |
| `STATELESS`                    | **不创建 Session，不发 Cookie** |



##### 获取postman验证

那么我该如何去获得postman的验证呢？

<img width="1201" height="681" alt="image" src="https://github.com/user-attachments/assets/65997099-cfb8-45ec-94f2-c5a2caa38e65" />


成功设置你的用户名和密码后；

可以成功得到对应的密码值
<img width="1201" height="309" alt="image" src="https://github.com/user-attachments/assets/0dd24c73-b301-4f18-91e8-d3247da4cfca" />




##### 如果你想要看postman是如何请求的？

左下角的Console:

可以看到这个格式
<img width="1037" height="637" alt="image" src="https://github.com/user-attachments/assets/dcb3571a-c204-4448-8bfc-8ca22600eca6" />

**这是「用户名 + 密码」用 `Base64` 编码后，放在 HTTP 请求头中，让服务器知道「你是谁」。**



##### 为什么使用`Base64`

| 目的          | 说明                                        |
| ------------- | ------------------------------------------- |
| **不是加密**  | `Base64 `**不是加密**，只是编码！任何人可解 |
| **兼容 HTTP** | 把 `:` 等特殊字符转成安全字符串             |
| **标准协议**  | RFC 7617 定义了 `Basic Auth` 格式           |

尝试解开他的信息：

https://www.base64decode.org/

<img width="464" height="514" alt="image" src="https://github.com/user-attachments/assets/e1079877-a476-4d6a-8e8f-a65fd9f0107f" />


我们可以看到他的格式是`admin:123456`



##### Spring Security 如何处理？

```
http.httpBasic(withDefaults());
```

- 读取 Authorization 头
- 提取 Basic  后的字符串
- `Base64` 解码 → 得到 user:密码
- 拆分 : → 用户名 + 密码
- 校验密码是否正确
- 成功 → Authentication 对象 → 放行





###  In-Memory Authentication

[01:07:44](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=4064s)


<img width="1201" height="905" alt="image" src="https://github.com/user-attachments/assets/272e8480-79ba-4ca6-9b1f-fae377fb51a7" />


##### 案例代码：

```java
@Bean
public UserDetailsService userDetailsService() {
    UserDetails user1 = User.withUsername("user1")
            .password("{noop}password")
            .roles("USER")
            .build();

    UserDetails admin = User.withUsername("admin")
            .password("{noop}password")
            .roles("ADMIN")
            .build();
	// 把用户装进内存中，返回 UserDetailsService
    return new InMemoryUserDetailsManager(user1, admin);
}
```

| 行   | 代码                          | 作用                                                   |
| ---- | ----------------------------- | ------------------------------------------------------ |
| 1    | `@Bean`                       | 告诉 Spring：**这个方法返回的对象要交给容器管理**      |
| 2    | `UserDetailsService`          | Spring Security **查找用户** 的核心接口                |
| 3    | `User.withUsername("user1")`  | 创建一个用户，用户名 `user1`                           |
| 4    | `.password("{noop}password")` | 设置密码为 `password`，`{noop}` = **不加密**（开发用） |
| 5    | `.roles("USER")`              | 给用户分配角色 `USER`（等价于 `ROLE_USER`）            |
| 6    | `.build()`                    | 构造 `UserDetails` 对象                                |
| 7    | `InMemoryUserDetailsManager`  | **内存用户管理器**，把用户存在 JVM 内存中              |



##### 对应流程图：

| 图中组件               | 你的代码对应                                            |
| ---------------------- | ------------------------------------------------------- |
| **UserDetailsService** | `userDetailsService()` 方法返回的对象                   |
| **findByUsername()**   | `InMemoryUserDetailsManager` 自动实现，内存中找 `user1` |
| **UserDetails**        | `User.withUsername(...).build()` 创建的对象             |
| **PasswordEncoder**    | `{noop}` → `NoOpPasswordEncoder`（明文对比）            |
| **Database**           | 内存（JVM），不是真实数据库                             |



##### `postman`发送请求：

| 步骤 | 图中位置                | 实际发生                                                    |
| ---- | ----------------------- | ----------------------------------------------------------- |
| 1    | Filter Chain            | 请求进入 `UsernamePasswordAuthenticationFilter`             |
| 2    | Authentication Filter   | 提取 `username` 和 `password`                               |
| 3    | Authentication Manager  | 创建 `UsernamePasswordAuthenticationToken`                  |
| 4    | Authentication Provider | 调用 `DaoAuthenticationProvider`                            |
| 5    | UserDetailsService      | 调用你的 `userDetailsService().loadUserByUsername("user1")` |
| 6    | 返回 UserDetails        | 找到内存中的 `user1` 对象                                   |
| 7    | PasswordEncoder         | 用 `{noop}` 对比 `password` == `password`                   |
| 8    | 认证成功                | 创建 `Authentication` 对象                                  |
| 9    | Security Context        | 存入 `SecurityContextHolder`                                |
| 10   | 放行                    | 进入你的 Controller                                         |

<img width="1201" height="586" alt="image" src="https://github.com/user-attachments/assets/b10f2dc2-e8e4-470e-b531-e7c81eaaf2e9" />




##### 为什么使用`{noop}`？

| 场景              | 是否可用               |
| ----------------- | ---------------------- |
| **快速学习/测试** | 可以                   |
| **生产环境**      | 禁止！明文密码可被破解 |



实际生产中：

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();  // 强加密
}

@Bean
public UserDetailsService userDetailsService(PasswordEncoder encoder) {
    UserDetails user1 = User.withUsername("user1")
            .password(encoder.encode("password"))  // 加密存储
            .roles("USER")
            .build();

    UserDetails admin = User.withUsername("admin")
            .password(encoder.encode("123456"))
            .roles("ADMIN")
            .build();

    return new InMemoryUserDetailsManager(user1, admin);
}
```



##### 总结：

**身份验证创建多个用户，以及我们在`InMemoryUserDetailsManager`内存中管理他们**





### Role Based Authorization

[01:17:47](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=4667s) 

这节是关于我们如何获取基于角色访问权限

主要涉及预授权的作用：在授权之前进行检查



##### 案例代码：

设计两个新的`API`：user and admin

新的两个注解：`@PreAuthorize("hasRole('USER')")`和`@EnableMethodSecurity`

```java
 @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public String userEndpoint() {
        return "Hello, User!";
    }

    @GetMapping("/admin")
    public String adminEndpoint() {
        return "Hello, Admin!";
    }
```

Security configuration

```java
@EnableMethodSecurity`
```



##### 注解的介绍：

`@EnableMethodSecurity` 开启方法级权限控制 

`@PreAuthorize("hasRole('USER')") `在方法执行前检查角色

| 注解                               | 位置                                 | 作用                                                         |
| ---------------------------------- | ------------------------------------ | ------------------------------------------------------------ |
| `@EnableMethodSecurity`            | 配置类上（和 `@Configuration` 同级） | **开启方法级安全注解**（`@PreAuthorize`、`@PostAuthorize` 等） |
| `@PreAuthorize("hasRole('USER')")` | Controller 方法上                    | **方法调用前**检查当前用户是否有 `ROLE_USER`                 |

| 表达式                           | 含义                |
| -------------------------------- | ------------------- |
| `hasRole('USER')`                | 有 `ROLE_USER`      |
| `hasAnyRole('USER','ADMIN')`     | 有其中一个          |
| `hasAuthority('READ')`           | 有自定义权限 `READ` |
| `authentication.name == 'admin'` | 用户名是 `admin`    |
| `isAuthenticated()`              | 已登录              |
| `permitAll()`                    | 所有人              |
| `denyAll()`                      | 拒绝所有            |



##### 测试结果：

| URL       | 结果                                                     |
| --------- | -------------------------------------------------------- |
| `/user`   | **200 OK** → `"Hello, User!"`                            |
| `/admin`  | **403 Forbidden** → `Access Denied`                      |
| `/public` | **200 OK**（因 `anyRequest().authenticated()` 仍需登录） |
<img width="1177" height="338" alt="image" src="https://github.com/user-attachments/assets/d15bdb9e-e8fa-49f3-92a7-9119a1592af0" />



这说明：**403 = “我认识你（已登录），但你没有权限访问这个资源”**

**已认证，但无权限**





### Enabling H2 Database

[01:25:22](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=5122s) 

我们加入H2 Database和JPA Data的依赖后：

```
spring.h2.console.enabled=true
```

尝试运行，发现链接不上



现在需要对`SecurityConfig`进行修改

```java
  @Bean
   // @Order(SecurityProperties.BASIC_AUTH_ORDER)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((requests) ->
                requests.requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated());
        http.sessionManagement(session
                -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        //http.formLogin(withDefaults());
        http.httpBasic(withDefaults());
        http.headers(headers ->
                headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
        //http.csrf(csrf -> csrf.disable());
        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }
```



| 配置项          | 代码                                             | 作用                              | 关键点                                |
| --------------- | ------------------------------------------------ | --------------------------------- | ------------------------------------- |
| **1. 请求授权** | `.requestMatchers("/h2-console/**").permitAll()` | **H2 控制台完全开放**（无需登录） | 开发调试必备                          |
|                 | `.anyRequest().authenticated()`                  | **其他所有请求必须登录**          | 核心安全策略                          |
| **2. 会话策略** | `.sessionCreationPolicy(STATELESS)`              | **无状态！不创建 Session**        | **无 `JSESSIONID` Cookie**            |
| **3. 认证方式** | `//http.formLogin(...)`                          | **禁用表单登录**                  | 避免 302 跳转                         |
|                 | `.httpBasic(withDefaults())`                     | **启用 Basic Auth**               | 每次请求带 `Authorization: Basic ...` |
| **4. 安全头**   | `.frameOptions(sameOrigin)`                      | **允许同源 iframe**               | 让 H2 控制台正常显示                  |
| **5. CSRF**     | `.csrf(csrf -> csrf.disable())`                  | **关闭 CSRF 防护**                | `STATELESS` 下必须关闭                |

我们现在进入了数据空中，那么我们就不需要在内存中存储数据

```java
   return new InMemoryUserDetailsManager(user1, admin);
```





### Using Database to Store User Credentials

[01:34:25](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=5665s) 



#### `userDetailsManager`

我们主要使用的`userDetailsManager`

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    DataSource datasource;

    @Bean
   // @Order(SecurityProperties.BASIC_AUTH_ORDER)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((requests) ->
                requests.requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated());
        http.sessionManagement(session
                -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        //http.formLogin(withDefaults());
        http.httpBasic(withDefaults());
        http.headers(headers ->
                headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }
    
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user1 = User.withUsername("user1")
                .password("{noop}password1")
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password("{noop}adminPass")
                .roles("ADMIN")
                .build();

        JdbcUserDetailsManager userDetailsManager
                = new JdbcUserDetailsManager(datasource);
        userDetailsManager.createUser(user1);
        userDetailsManager.createUser(admin);
        return userDetailsManager;
        //return new InMemoryUserDetailsManager(user1, admin);
    }

}

```



```java
    JdbcUserDetailsManager userDetailsManager
            = new JdbcUserDetailsManager(datasource);
    userDetailsManager.createUser(user1);
    userDetailsManager.createUser(admin);
    return userDetailsManager;
```

将数据更改进入数据库中，而不是原来的内存中。



#### 问题使用H2数据库需要的配置

但是由于我们使用的是H2数据库，它本身是存于内存中的，每次运行都会清除数据，我们需要在源程序中创建一个文件`resource` : `schema.sql`用于创建新的表，临时存放数据

我们可以访问GitHub，找到对应表的模板

https://github.com/spring-projects/spring-security/blob/main/core/src/main/resources/org/springframework/security/core/userdetails/jdbc/users.ddl



将内容复制到`schema.sql`中

such：

```sql
create table users(username varchar_ignorecase(50) not null primary key,password varchar_ignorecase(500) not null,enabled boolean not null);
create table authorities (username varchar_ignorecase(50) not null,authority varchar_ignorecase(50) not null,constraint fk_authorities_users foreign key(username) references users(username));
create unique index ix_auth_username on authorities (username,authority);
```





##### 运行结果：

<img width="1201" height="703" alt="image" src="https://github.com/user-attachments/assets/edae6850-da7b-4569-aaee-9083929613d0" />




#### 注意的点：

H2数据库需要进行的配置，但是如果使用的是其他类型数据库存放数据，那么这些配置可以不必使用

**使用 schema.sql + data.sql 自动初始化表和测试用户**

**不要在代码中硬编码 createUser，改用 data.sql 或启动时检查**

**生产环境关闭 H2 Console**

**使用 UserDetailsManager 接口而非具体实现，便于切换**



但是很显然，我们的`password`,是可见的，这不符合安全的规定，所以我们要加密`password`



### What is Hashing and Why It's Important?

[01:48:08](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=6488s) 

##### 哈希

哈希（Hashing） 是一种将 任意长度输入 映射为 固定长度输出 的 单向函数。



BCrypt 是一种 专为密码存储设计的哈希算法，基于 Blowfish 加密算法，具有以下关键特性：

##### BCrypt特性：

| 特性                            | 说明                                      |
| ------------------------------- | ----------------------------------------- |
| **自带盐（Salt）**              | 自动生成随机盐，防止彩虹表攻击            |
| **可调成本因子（Cost Factor）** | 控制计算复杂度，抵御硬件提速              |
| **自包含格式**                  | 哈希值中包含：算法标识 + 成本 + 盐 + 哈希 |
| **自适应**                      | 未来硬件更快？提高成本因子即可            |



原理逻辑图：

```
用户注册
   │
   ▼
输入明文密码：  "123456"
   │
   ▼
BCrypt 加密（自动加盐 + 慢哈希）
   │
   ▼
生成哈希值（60字符）：
$2a$12$AbCdEfGhIjKlMnOpQrStUvWxYz1234567890abcdefghiJKL
   │
   ▼
存入数据库（users 表）：
username: zhangsan
password: $2a$12$AbCdEfGhIjKlMnOpQrStUvWxYz1234567890abcdefghiJKL
enabled: 1
   │
   ▼
用户登录
   │
   ▼
输入明文密码：  "123456"
   │
   ▼
从数据库读取哈希值
   │
   ▼
BCrypt.matches("123456", 数据库中的哈希值)
   │
   ▼
返回 true → 登录成功
```









### Password Encoding and Hashing

[01:53:31](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=6811s) 

{noop}代表了明文，不对密码进行任何处理

现在使用`HashIng `和 `BCrypt`进行内容加密

#### 加密后的代码：

```java
@Bean
public UserDetailsService userDetailsService() {
    UserDetails user1 = User.withUsername("user1")
            .password(passwordEncoder().encode("password1"))
            .roles("USER")
            .build();

    UserDetails admin = User.withUsername("admin")
            .password(passwordEncoder().encode("adminPass"))
            .roles("ADMIN")
            .build();

    JdbcUserDetailsManager userDetailsManager
            = new JdbcUserDetailsManager(datasource);
    userDetailsManager.createUser(user1);
    userDetailsManager.createUser(admin);
    return userDetailsManager;
    //return new InMemoryUserDetailsManager(user1, admin);
}

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

##### 核心

```java
.password(passwordEncoder().encode("adminPass"))
```

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```



#### 运行成功加密

<img width="1142" height="236" alt="image" src="https://github.com/user-attachments/assets/b6238681-f0ee-461c-b73a-8d2aba9b0f25" />





###  JWT | What is it and Why Use it?

[01:59:04](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=7144s)

##### 简述`JWT`

**JWT = JSON Web Token** **作用 = 现代 Web 应用的"通行证"**

可以访问jwtio

<img width="1201" height="581" alt="image" src="https://github.com/user-attachments/assets/c58bc4c0-bd56-4634-bc54-c59756787668" />


左边部分展示了基本的`JWT`展现形式，

右边部分一一对应，简述了所储存的信息

- header

- payload

- signature verification

  

#### 没有`JWT`后果

> **“没有 JWT，我们的 Token 系统会存在以下问题：”**

1. **没有高级功能（如过期时间）** → 无法自动让 Token 失效，需手动管理会话生命周期。
2. **容易被轻易解码** → Token 内容透明，攻击者可直接读取用户信息。
3. **是否应该自己搞“自定义 Token 系统”？** → **不推荐！** 自己造轮子容易出错，JWT 是行业标准，安全且成熟。



#### `JWT`对应流程

<img width="1201" height="597" alt="image" src="https://github.com/user-attachments/assets/ce64a244-fe5c-48be-81d1-2598734f73d2" />


| 步骤  | 主体          | 动作                                                         |
| ----- | ------------- | ------------------------------------------------------------ |
| **1** | 用户          | **尝试登录**（输入用户名/密码）                              |
| **2** | 服务器        | **生成 JWT Token**（验证成功后）                             |
| **3** | 服务器 → 用户 | **下发 Token**（响应中返回）                                 |
| **4** | 用户 → 服务器 | **后续 API 请求携带 Token**（Header: `Authorization: Bearer `） |
| **5** | 服务器        | **验证 Token**（签名、过期时间、发行者等）                   |
| **6** | 服务器 → 用户 | **授权通过 → 返回数据** **或拒绝 → 返回 401/403 错误**       |





##### **How is Token sent**

> **JWT Token 通过 HTTP Authorization 头部发送**

##### **标准格式：**

```
Authorization: Bearer <token>
```

- `Bearer`：表示使用 Bearer Token 认证方式（OAuth2 标准）
- `<token>`：完整的 JWT 字符串（如 eyJhbGciOi...）





### Understanding the Implementation

[02:07:47](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=7667s) 

<img width="379" height="486" alt="image" src="https://github.com/user-attachments/assets/26f65c4e-b60b-4c71-a246-b92a8c348487" />


| 组件                    | 作用                                        | 关键方法                                                     |
| ----------------------- | ------------------------------------------- | ------------------------------------------------------------ |
| **`JwtUtils`**          | JWT 核心工具类                              | `generateToken()`, `validateToken()`, `getUsernameFromToken()` |
| **`AuthTokenFilter`**   | 自定义过滤器（继承 `OncePerRequestFilter`） | `doFilterInternal()` → 提取 `Authorization` 头 → 验证 Token → 设置认证上下文 |
| **`AuthEntryPointJwt`** | 未登录/认证失败处理器                       | `commence()` → 返回 `401 Unauthorized` + JSON 错误           |
| **`SecurityConfig`**    | Spring Security 配置中心                    | `securityFilterChain()` → 添加 `AuthTokenFilter` → 配置无状态会话 |







###  Setting Up the Project

[02:12:53](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=7973s)

添加对应依赖，`spring.io`是没有，可以尝试

https://github.com/jwtk/jjwt?tab=readme-ov-file#maven

添加依赖





###  Implementing JwtUtils

[02:15:22](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=8122s)

```java
@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${spring.app.jwtSecret}")
    private String jwtSecret;

    @Value("${spring.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    public String getJwtFromHeader(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");
        logger.debug("Authorization Header: {}", bearerToken);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    public String generateTokenFromUsername(UserDetails userDetails) {
        String username = userDetails.getUsername();
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key())
                .compact();
    }

    public String getUserNameFromToken(String authToken) {
        return Jwts.parser()
                .verifyWith((SecretKey) key())
                .build()
                .parseSignedClaims(authToken)
                .getPayload()
                .getSubject();
    }

    public Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }


    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build()
                    .parseSignedClaims(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

}
```



| 方法                                                 | 功能                             | 输入                 | 输出                       | 关键点                                           |
| ---------------------------------------------------- | -------------------------------- | -------------------- | -------------------------- | ------------------------------------------------ |
| `getJwtFromHeader(HttpServletRequest request)`       | **从 HTTP 请求头提取 JWT Token** | `HttpServletRequest` | `String`（Token）或 `null` | 读取 `Authorization` 头，截取 `Bearer ` 后的部分 |
| `generateTokenFromUsername(UserDetails userDetails)` | **根据用户信息生成 JWT Token**   | `UserDetails`        | `String`（完整 JWT）       | 设置 `sub`、`iat`、`exp`，用密钥签名             |
| `getUserNameFromToken(String authToken)`             | **从 JWT Token 中提取用户名**    | `String`（Token）    | `String`（用户名）         | 解析 `sub` 字段                                  |
| `key()`                                              | **生成签名密钥（SecretKey）**    | 无                   | `Key`                      | Base64 解码 `jwtSecret` → HMAC-SHA 密钥          |
| `validateJwtToken(String authToken)`                 | **验证 JWT Token 是否合法**      | `String`（Token）    | `boolean`                  | 捕获 4 类异常，返回 `true/false`                 |



并且需要配置对应的设置：

```properties
spring.app.jwtSecret: a2V5LXNlY3JldC1mb3ItdGVzdC1wdXJwb3NlLW9ubHkxMjM0NTY3ODkw  # Base64 编码
spring.app.jwtExpirationMs: 86400000 #对应一天
```



### Creating Custom Filter

[02:26:24](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=8784s) 

```java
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
import org.springframework.util.StringUtils;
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
        logger.debug("AuthTokenFilter called for URI: " + request.getRequestURI());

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
            logger.error("Cannot set user authentication: {}", e);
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
```

白话下这段：

<img width="770" height="478" alt="image" src="https://github.com/user-attachments/assets/fb45e1c8-c922-4087-8418-b4866b0d8ad1" />






#### 个人问题：

###### URL和URI的区别：

| 术语    | 包含什么                                  | 例子                                              |
| ------- | ----------------------------------------- | ------------------------------------------------- |
| **URL** | **完整地址**（协议 + 域名 + 路径 + 参数） | `https://api.example.com:8080/user/123?name=john` |
| **URI** | **路径部分**（或更广义的资源标识）        | `/user/123?name=john`                             |



####  **日志打印** 中：

```
logger.debug("AuthTokenFilter called for URI: " + request.getRequestURI());
```

```
logger.debug("AuthTokenFilter.java: {}" , jwt);
```

> **为什么有的用 + 拼接，有的用 {} 占位？**

> - \+ 是 **字符串拼接**（老方式，效率低）
> - {} 是 **SLF4J 占位符**（**推荐方式**，性能高、类型安全）



```java
logger.error("Cannot set user authentication: {}" , e);
// Fewer arguments provided (0) than placeholders specified (1)
```

这段是我遇到的日志信息，

###### 正确写法：

###### 方式 1：**打印异常信息 + 堆栈**（**生产最推荐**）

```java
logger.error("Cannot set user authentication: {}", e, e);
```

> **SLF4J 特殊规则**： **最后一个参数是 Throwable → 自动打印堆栈！**

------

###### 方式 2：**只打印异常消息**（不打印堆栈）

```java
logger.error("Cannot set user authentication: {}", e.getMessage());
```



##### 总结：

在生产中，最好使用`{}占位符`+`,`最佳



### Defining AuthEntryPointJwt

[02:36:18](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=9378s) 

> **当用户未认证（无 Token / Token 无效）时，统一返回结构化 JSON 错误响应，状态码 401，并记录日志。**

```java
package com.ecommerce.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException, ServletException {

        logger.error("Unauthorized error: {}", authException.getMessage());
        System.out.println(authException);

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

       final Map<String, Object> body = new HashMap<String, Object>();
       body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
       body.put("error", "Unauthorized");
       body.put("message", authException.getMessage());
       body.put("path", request.getServletPath());

       final ObjectMapper mapper = new ObjectMapper();
       mapper.writeValue(response.getWriter(), body);
    }
}
```





### Sign-in Flow

[02:40:13](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=9613s) 

设计两个实体类 `LoginRequest` 和 `LoginResponse`

```java
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private String username;  // 用户名
    private List<String> roles; // 角色列表
    private String jwtToken;  // JWT令牌

}

```



```java
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    private String username; // 登录用户名

    private String password; // 登录密码
}

```



core context:

```java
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
```



- 用户提交用户名密码 → Spring Security 认证 → 成功生成 JWT Token 并返回用户信息 → 失败返回 401 错误 → 实现无状态登录。



### Managing Security Configurations

[02:52:16](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=10336s) 

对原本的Security进行修改：

原本：

```java
 @Autowired
 DataSource datasource;

 @Bean
 public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
     return config.getAuthenticationManager();
 }
 @Bean
// @Order(SecurityProperties.BASIC_AUTH_ORDER)
 SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
     http.authorizeHttpRequests((requests) ->
             requests.requestMatchers("/h2-console/**").permitAll()
                     .anyRequest().authenticated());
     http.sessionManagement(session
             -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
     //http.formLogin(withDefaults());
     http.httpBasic(withDefaults());
     http.headers(headers ->
             headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));
     http.csrf(AbstractHttpConfigurer::disable);
     return http.build();
 }
```



优化改良后：

```java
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
                .requestMatchers("/api/signin").permitAll()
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
     * 首次启动时创建两个默认用户：
     * - user1 / password1 → ROLE_USER
     * - admin / adminPass → ROLE_ADMIN
     * </p>
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user1 = User.withUsername("user1")
                .password(passwordEncoder().encode("password1"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("adminPass"))
                .roles("ADMIN")
                .build();

        // 使用JDBC 管理用户（CRUD）
        JdbcUserDetailsManager userDetailsManager
                = new JdbcUserDetailsManager(dataSource);
        userDetailsManager.createUser(user1);
        userDetailsManager.createUser(admin);
        return userDetailsManager;
        // 内存用户开发调试用的
        //return new InMemoryUserDetailsManager(user1, admin);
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

```



### Testing Changes

[03:00:04](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=10804s) 

从设计到现在已经完成了全部的`JWT`和测试功能，现在进行测试运行

```
[org.springframework.security.core.userdetails.UserDetailsService]: Factory method 'userDetailsService' threw exception with message: PreparedStatementCallback; bad SQL grammar [insert into users (username, password, enabled) values (?,?,?)]
```

这个你试图用 `JdbcUserDetailsManager.createUser() `插入用户，但数据库中 `users `表 不存在或结构不对，导致 `SQL `语法错误！

这个主要是因为使用H2

| 数据库                 | 默认行为                         |
| ---------------------- | -------------------------------- |
| **H2（内存模式）**     | 启动时数据库为空，**无任何表**   |
| **MySQL / PostgreSQL** | 通常有初始化脚本，**可能已建表** |

#### 解决办法：

##### 1.创建设计数据库表的脚本

​	**在 src/main/resources/schema.sql 中添加：**

```sql
-- Spring Security 标准用户表
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    password VARCHAR(500) NOT NULL,
    enabled BOOLEAN NOT NULL
);

-- 权限表
CREATE TABLE IF NOT EXISTS authorities (
    username VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    CONSTRAINT fk_authorities_users FOREIGN KEY(username) REFERENCES users(username)
);
CREATE UNIQUE INDEX IF NOT EXISTS ix_auth_username ON authorities (username, authority);
```

​	**在 application.yml 启用自动执行：**

```yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
  sql:
    init:
      mode: always   # 启动时自动执行 schema.sql
```



##### 2.对原先内存数据进行修改

原本：

```java
   @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user1 = User.withUsername("user1")
                .password(passwordEncoder().encode("password1"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("adminPass"))
                .roles("ADMIN")
                .build();

        // 使用JDBC 管理用户（CRUD）
        JdbcUserDetailsManager userDetailsManager
                = new JdbcUserDetailsManager(dataSource);
        userDetailsManager.createUser(user1);
        userDetailsManager.createUser(admin);
        return userDetailsManager;
        // 内存用户开发调试用的
        //return new InMemoryUserDetailsManager(user1, admin);
    }
```

优化后：

```java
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
            UserDetails user1 = User.withUsername("user1")
                    .password(passwordEncoder().encode("password1"))
                    .roles("USER")
                    .build();

            UserDetails admin = User.withUsername("admin")
                    .password(passwordEncoder().encode("adminPass"))
                    .roles("ADMIN")
                    .build();

            // 可能造成用户重复插入，但先测试
            JdbcUserDetailsManager userDetailsManager = new
                    JdbcUserDetailsManager(dataSource);

            userDetailsManager.createUser(user1);
            userDetailsManager.createUser(admin);
        };
    }
```



尝试在`postman`中测试：

对应设置：
<img width="518" height="288" alt="image" src="https://github.com/user-attachments/assets/e11dcf58-6d84-4057-9171-650146233cdf" />




在Body中插入：

```json
{
    "username":"user1",
    "password":"password1"
}
```

运行得到这样的错误：

```json
{
    "path": "/signin",
    "error": "Unauthorized",
    "message": "Full authentication is required to access this resource",
    "status": 401
}
```

> **访问了 /signin 登录接口，但 Spring Security 认为它“需要认证” → 触发了 AuthEntryPointJwt → 返回 401！**

修改`SecurityConfig`：

```java
@Bean
SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
    // 授权规则
    http.authorizeHttpRequests(authorizeRequests ->
    authorizeRequests.requestMatchers("/h2-console/**").permitAll()
            .requestMatchers("/signin").permitAll()
            .anyRequest().authenticated());
```



再次尝试出现错误：

```java
{
    "path": "/error",
    "error": "Unauthorized",
    "message": "Full authentication is required to access this resource",
    "status": 401
}
```

> **访问了一个受保护的接口（或 /error 端点），但没有提供有效的 JWT Token → Spring Security 触发 AuthEntryPointJwt → 返回 401 错误！**



最后成功得到：

<img width="1201" height="769" alt="image" src="https://github.com/user-attachments/assets/cf6c0e59-4067-44df-8730-98403f23df4f" />




对其他用户进行测试：`user1`

访问hello页面进入

记住配置：

<img width="1201" height="442" alt="image" src="https://github.com/user-attachments/assets/cb5ac8e2-2c47-4fa1-a65a-e1d2d819e1ea" />


但是没有成功使用`jwtToken`

是因为缺少了配置：

```properties
logging.level.org.springframework=DEBUG
logging.level.org.hibernate.SQl=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.com.ecommerce.security=DEBUG
```



配置成功后就可以成功得到想要的值了;

<img width="1130" height="324" alt="image" src="https://github.com/user-attachments/assets/13345664-aa68-4b7f-853e-d62274ddff72" />


现在能用 JWT 成功访问受保护接口，**正是因为在 Token 中写入了 `ROLE_USER` 并且 Spring Security 能够识别它。**

那么现在再次尝试使用：`user1`生成的令牌去看看能否登录`admin`？

肯定是访问不了：


<img width="1085" height="683" alt="image" src="https://github.com/user-attachments/assets/9120cb40-e7fe-4f39-bd6b-5df24cf095e8" />




#### **注意的：**

- Authorization选择“No Auth”
- key值：Authorization 
- Value: Bearer <>

#### 配置：

```
logging.level.org.springframework=DEBUG
logging.level.org.hibernate.SQl=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.com.ecommerce.security=DEBUG
```

优化存储信息：

/**
     * 用户认证服务：基于 JDBC 从数据库加载用户信息
          * <p>
          * 返回 JdbcUserDetailsManager 实例，支持动态增删改查用户
          * </p>
     ​     */
    ​    @Bean
    ​    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    ​    }

```java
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
        UserDetails user1 = User.withUsername("user1")
                .password(passwordEncoder().encode("password1"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("adminPass"))
                .roles("ADMIN")
                .build();

        // 可能造成用户重复插入，但先测试
        JdbcUserDetailsManager userDetailsManager = new
                JdbcUserDetailsManager(dataSource);

        userDetailsManager.createUser(user1);
        userDetailsManager.createUser(admin);
    };
}
```





### Authentication Using PostgreSQL

[03:15:12](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=11712s) 

在项目的PostgreSQL配置：

```properties
#PostgreSQL context demo
spring.datasource.url=jdbc:postgresql://localhost:5432/<db>
spring.datasource.username=postgres
spring.datasource.password=<Your-password-here>

# 作用：决定你是否自动建表或者其他行为
spring.jpa.hibernate.ddl-auto=none
# 作用：使用PostgreSQL方言
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```



#### 为什么要使用数据库方言？

使用 **SQL 方言（Dialect）** 的原因，是因为**不同数据库的 SQL 语法和行为不完全一致**，而 Hibernate / JPA 需要根据数据库类型生成对应的 SQL。

> **同一段 ORM 代码（比如 JPA），不同数据库要生成不同的 SQL，方言就是适配器。**





```
"D:\software\postgresql\bin\psql.exe" -U postgres -h 127.0.0.1 -p 5432 -c "\l"
```



那么现在我们需要修改的内容很多：

比如这个

```sql
create table users(username varchar_ignorecase(50) not null primary key,password varchar_ignorecase(500) not null,enabled boolean not null);
create table authorities (username varchar_ignorecase(50) not null,authority varchar_ignorecase(50) not null,constraint fk_authorities_users foreign key(username) references users(username));
create unique index ix_auth_username on authorities (username,authority);
```

- PostgreSQL 不认识 varchar_ignorecase 和 create unique index ... on ... (col) 的 H2 写法

- → 启动时报 SQL Grammar Exception，users 表建不了 
- → JdbcUserDetailsManager 插入用户失败



需要更新数据库的写法（目的是为了让数据库可以正确识别属于自己的sql语句）：

```sql
-- 删除旧表（如果存在）
DROP TABLE IF EXISTS authorities;
DROP TABLE IF EXISTS users;

-- 创建 users 表
CREATE TABLE users (
                       username VARCHAR(50) NOT NULL PRIMARY KEY,
                       password VARCHAR(500) NOT NULL,
                       enabled BOOLEAN NOT NULL
);

-- 创建 authorities 表
CREATE TABLE authorities (
                             username VARCHAR(50) NOT NULL,
                             authority VARCHAR(50) NOT NULL,
                             CONSTRAINT fk_authorities_users FOREIGN KEY (username) REFERENCES users(username)
);

-- 为 authorities 表创建唯一索引，防止同一用户重复权限
CREATE UNIQUE INDEX ix_auth_username ON authorities (username, authority);
```



#### 问题情况发现？

**有一种情况好像是可以的，比如我要连接的数据库表已经建好，好像是不会有这样的错误，是因为不执行吗，还是spring.jpa.hibernate.ddl-auto的设置问题？**

**Spring Boot 数据库初始化机制的核心区别**

- 如果数据库表已存在，JdbcUserDetailsManager.createUser() 会直接执行 INSERT， 而 schema.sql 不会执行 → 所以不会报 varchar_ignorecase 错误！

```yml
spring:
  jpa:
    hibernate:
      ddl-auto: none        # 关闭自动建表
  sql:
    init:
      mode: always          # 表不存在时建表
      schema-locations: classpath:schema.sql
```



#### 问题描述：

我描述下如果只是更改schema.sql文件还是不够的，

原本利用H2数据库来测试，现在我切换成postgresql去测试，前面解决了sql语句识别的问题，

但是由于h2数据库是在内存中的数据存储形态，而postgresql是生产级别，他是有外部存储的，也就是不像是h2运行完成后建表，运行结束时候自动释放，

但是在springBoot原本是不会要求我们手动处理这个错误的，但是如果只是执行正确的schema.sql文件，会显示插入错误，为了解决这个我们只能进行手动处理DataSource

##### 错误信息查看：

```java
ERROR: duplicate key value violates unique constraint "users_pkey"
Detail: Key (username)=(user1) already exists.
```

所以我们要写一个对应的配置类：

##### 配置

```java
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

```



**但是我发现，这种手动处理DataSource的方式好像只用执行一次，当我postgreSql中有对应数据时，不再执行？**

- DataSourceInitializer 默认只执行一次（Spring 容器启动时），不会重复执行，即使你重启应用，只要 schema.sql 中的语句是幂等的（如 CREATE TABLE IF NOT EXISTS），它也会安全跳过！



运行成功：
<img width="1026" height="1215" alt="image" src="https://github.com/user-attachments/assets/7e1bffa0-7d49-4e34-95b9-4c71e3112131" />


接下来，去`postman`进行测试处理

和昨天是一样的，



> **“数据库换了、代码改了、日志看了、令牌查了……** **最后发现：Postman 没选 JSON ”**



###  Authentication Using MySQL

[03:44:35](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=13475s)

那么尝试MySQL吧

**首先记得在`pom`文件中添加依赖**

```properties
#MYSQL context demo
spring.datasource.url=jdbc:mysql://localhost:3306/<db>
spring.datasource.username=root
spring.datasource.password=123456

spring.jpa.hibernate.ddl-auto=none
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```



我们不需要改schema.sql的内容，因为`MySQL`和`Postgresql`是兼容的

运行测试：（这次我尝试把DataSource去掉）

发现确实没有生成表。

| 你以为                    | 真相                                        |
| ------------------------- | ------------------------------------------- |
| “Spring Boot 会自动建表”  | 不会！除非你配置 `ddl-auto` 或 `schema.sql` |
| “`datasource` 配置就够了” | 不够！它只连数据库，不建表                  |



最后测试结果和postgresql基本一致。





### 上述测试问题概述：

描述下我刚刚测试登录验证出现的问题，我使用了不同数据库去理解JWT的机制，h2，postgresql，mysql，h2是一次测试，我准备了几个测试，
首先有个公共路径(hello),我只要取得token，我就可以访问，其中有两个账户admin和user1，原来设想是admin的token只能登录自己的(admin)，user1也是这样
admin的功能是正常的，但是user1，他居然都可以访问(包括访问admin)，我觉得这是个bug，所以我尝试修复，最后我只能强制指定给URL分配权限，解决了这个，但是我觉得可能还是原本写的有问题。

结论：授权规则有问题

解决办法：

```java
// 授权规则
        http.authorizeHttpRequests(authorizeRequests ->
        authorizeRequests.requestMatchers("/h2-console/**").permitAll()
                .requestMatchers("/signin").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/user/**").hasRole("USER")
                .anyRequest().authenticated());
```



2025.11.6找到了上述问题的解决办法：







### 还有选取方式的问题：

自述：

我总结下spring boot 创建表，我原本的逻辑是在框架内容利用schema.sql创建一张表的信息，然后通过datasource进行数据初始化， 上述的方法都在在第一次启用数据库的时候的解决方案， 现在有第二种解决方法，可以直接在例如mysql，终端上执行原先schema.sql的语句，然后把框架schema.sql和datasource,全部删除，也可以达成一样的效果

| 对比项                       | 方式一：框架自动建表     | 方式二：手动建表             |
| ---------------------------- | ------------------------ | ---------------------------- |
| 操作地点                     | Spring Boot 内部         | 数据库终端 / 客户端          |
| 优点                         | 启动自动化、适合开发测试 | 控制更精准、适合生产部署     |
| 缺点                         | 易误删、依赖配置         | 需手动维护 SQL               |
| 是否需 schema.sql            | ✅ 需要                   | ❌ 不需要（可手动执行后删除） |
| 是否依赖 datasource 初始化器 | ✅ 是                     | ❌ 否                         |



###  Register User Functionality

[04:01:45](https://www.youtube.com/watch?v=Uc2LZFVxHoM&t=14505s) 

现在我们讨论到如何去插入一个新的用户，我们原来使用的方式是利用`CommandLineRunner`的方式去插入数据

在`SecurityConfig`中

```java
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
        UserDetails user1 = User.withUsername("user1")
                .password(passwordEncoder().encode("password1"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("adminPass"))
                .roles("ADMIN")
                .build();

        // 可能造成用户重复插入，但先测试
        JdbcUserDetailsManager userDetailsManager = new
                JdbcUserDetailsManager(dataSource);

        userDetailsManager.createUser(user1);
        userDetailsManager.createUser(admin);
    };
}
```



那么现在还有另外一种方式通过创建`UserController`Api方式传入用户

```java
@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/users")
    public String createUser(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String role) {

        JdbcUserDetailsManager userDetailsManager
                = new JdbcUserDetailsManager(dataSource);

        // 检查用户是否存在
        if (userDetailsManager.userExists(username)) {
            return "User already exists";
        }

        UserDetails user = User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles(role)
                .build();

        userDetailsManager.createUser(user);
        return "User created successfully";
    }
}
```



#### 两种方法对比总结：

| 特性                     | `CommandLineRunner`（启动时初始化） | `UserController API`（运行时创建）                     |
| ------------------------ | ----------------------------------- | ------------------------------------------------------ |
| 执行时机                 | 应用启动时执行一次                  | 运行期间通过 HTTP 请求触发                             |
| 是否幺多人可操作         | 否（仅开发/部署时用）               | 是（管理员可随时添加用户）                             |
| 是否幂等（重复执行安全） | 否（会报错或重复插入）              | 是（你加了 `userExists` 判断）                         |
| 适合场景                 | 初始化默认账号（如 admin）          | 提供用户注册/后台管理功能                              |
| 安全性                   | 高（不暴露接口）                    | 需加权限控制（如 `@PreAuthorize("hasRole('ADMIN')")`） |
| 灵活性                   | 低                                  | 高                                                     |



#### 核心结论：

> **测试/初始化用 CommandLineRunner（安全、一次、幂等）** 
>
> **生产运行时加用户用 API + 权限控制（灵活、可运营）**



#### 两种方式是否可以共同使用？

答案是可以同时使用，

但是需要对`commandLineRunner`进行修改，加入 if (!userExists(...)) 判断！

##### 这是为了：

1. **防止重复插入**
2. **支持多次重启**
3. **与 API 安全协同**
4. **实现幂等初始化**

```java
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
```



##### 最佳实践：**统一使用同一个 JdbcUserDetailsManager Bean**

不要在 CommandLineRunner 里 new JdbcUserDetailsManager(dataSource)！



那么现在进行测试：

1.测试`SecurityConfig`

环境使用： Mysql 8.0版本

预期结果：加入判断后，重新加载数据，正常显示！

实际结果：正常
<img width="1201" height="364" alt="image" src="https://github.com/user-attachments/assets/6cb96d49-f2fe-404d-84b8-f58c57cd9f60" />


2.测试通过`API`是否可以加入数据

方法：根据
<img width="1187" height="854" alt="image" src="https://github.com/user-attachments/assets/fab408e6-b7c9-4116-9056-2ffaacaf9338" />


预测结果：失败加入用户user2

原因：因为没有添加`JWT`令牌



3.既然失败了，我们测试下user和admin生成的令牌是否可以成功插入数据？

结果成功插入，`User created successfully`

数据库的`user`和`authorities`数据正常



#### 总结测试出现的问题：

1.如何让用户注册到应用程序中？

​	这个功能通过已有的用户`user`和管理员`Admin`的`JWT令牌`可以成功创建

2.如何创建此端点？

​	看实际情况需求，进行更改，例如：我不想通过`JWT令牌`即可创建新的用户

我们只需要加入安全配置;

```
.requestMatchers("/api/public/**").permitAll()
```

这个语句是允许`/api/public/**`的通过，不需要进行`JWT`检查

注：为了规范性，我将地址修改成`/api/public/users`



#### 进行优化测试：

- 存在令牌进行测试

<img width="641" height="376" alt="image" src="https://github.com/user-attachments/assets/c75b5a57-f37c-4b05-a753-201f1546a367" />


得到`User already exists`的结果

- 无令牌测试

预期可以通过，不会得到401

<img width="530" height="364" alt="image" src="https://github.com/user-attachments/assets/60b56916-bada-4133-bb3d-befafabbb88c" />

功能正常！



那么我只想要让管理员`admin`创建用户，

```
    @PreAuthorize("hasRole('ADMIN')")
```

这样不论是`user`的`JWT令牌`，还是公共都无法创建，得到401的状态码
