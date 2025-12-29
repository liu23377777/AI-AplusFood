package com.aplus.food.controller;

import com.aplus.food.entity.AdminUser;
import com.aplus.food.entity.User;
import com.aplus.food.mapper.AdminUserMapper;
import com.aplus.food.mapper.UserMapper;
import com.aplus.food.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin // 允许前端跨域请求
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AdminUserMapper adminUserMapper;

    /**
     * 登录接口
     */
    /**
     * 登录接口 (融合管理员和普通用户)
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> data) {
        String username = data.get("username");
        String password = data.get("password");

        Map<String, Object> res = new HashMap<>();

        // 1. 优先检查管理员表 (去数据库查，不再写死 "admin" 和 "123456")
        AdminUser adminUser = adminUserMapper.login(username, password);

        if (adminUser != null) {
            // 如果在管理员表里找到了匹配的账号密码
            res.put("code", 202);
            res.put("msg", "识别到管理员身份，请进行手机号验证");
            // 注意：这里不要返回 token 或 role，因为还没验证手机号
            return res;
        }

        // 2. 如果不是管理员，检查普通用户表
        User user = userService.login(username, password);

        if (user != null) {
            res.put("code", 200);
            res.put("msg", "登录成功");
            res.put("username", user.getUsername());
            res.put("role", "USER");
        } else {
            res.put("code", 400);
            res.put("msg", "用户名或密码错误");
        }
        return res;
    }

    /**
     * 管理员第二步：手机号验证
     */
    @PostMapping("/admin/verify")
    public Map<String, Object> verifyAdmin(@RequestBody Map<String, String> data) {
        String username = data.get("username");
        String phone = data.get("phone");

        Map<String, Object> res = new HashMap<>();

        // 去数据库查：用户名 和 手机号 必须同时匹配
        AdminUser admin = adminUserMapper.verify(username, phone);

        if (admin != null) {
            res.put("code", 200);
            res.put("msg", "管理员登录成功");
            res.put("username", "管理员" + admin.getUsername()); // 返回数据库里的真实用户名
            res.put("role", "ADMIN");
        } else {
            res.put("code", 403);
            res.put("msg", "管理员验证失败：用户名或手机号不匹配");
        }
        return res;
    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> res = new HashMap<>();

        // 校验逻辑
        if (userMapper.checkUsername(user.getUsername()) > 0) {
            res.put("code", 400);
            res.put("msg", "用户名已存在");
            return res;
        }
        if (userMapper.checkPhone(user.getPhone()) > 0) {
            res.put("code", 400);
            res.put("msg", "手机号已注册，请检查您的手机号输入是否正确");
            return res;
        }

        userMapper.register(user);
        res.put("code", 200);
        res.put("msg", "注册成功");
        return res;
    }

    // --- 管理员使用的接口 ---
    @GetMapping("/admin/users")
    public List<User> listUsers() {
        return userMapper.findAllUsers();
    }

    @DeleteMapping("/admin/users/{id}")
    public Map<String, Object> deleteUser(@PathVariable Long id) {
        userMapper.deleteUser(id);
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "删除成功");
        return res;
    }
}