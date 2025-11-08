package com.ecommerce.security.jwt;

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
