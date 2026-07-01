package com.itheima.controller;

import com.itheima.pojo.LoginInfo;
import com.itheima.pojo.Result;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import com.itheima.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody User req) {
        User user = userService.login(req.getUsername(), req.getPassword());
        if (user != null) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            claims.put("role", user.getRole());
            String token = JwtUtils.generateJwt(claims);
            LoginInfo info = new LoginInfo();
            info.setId(user.getId());
            info.setUsername(user.getUsername());
            info.setName(user.getName());
            info.setRole(user.getRole());
            info.setToken(token);
            return Result.success(info);
        }
        return Result.error("用户名或密码错误");
    }
}
