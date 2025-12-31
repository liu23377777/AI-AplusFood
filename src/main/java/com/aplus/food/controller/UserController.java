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
import java.util.regex.Pattern;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 登录接口
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> data) {
        String username = data.get("username");
        String password = data.get("password");
        Map<String, Object> res = new HashMap<>();

        // 1. 优先检查管理员
        AdminUser adminUser = adminUserMapper.login(username, password);
        if (adminUser != null) {
            res.put("code", 202);
            res.put("msg", "识别到管理员身份，请进行手机号验证");
            return res;
        }

        // 2. 检查普通用户
        User user = userService.login(username, password);
        if (user != null) {
            res.put("code", 200);
            res.put("msg", "登录成功");
            res.put("username", user.getUsername());
            res.put("id", user.getId()); // 返回ID供前端获取个人信息
            res.put("role", "USER");
        } else {
            res.put("code", 400);
            res.put("msg", "用户名或密码错误");
        }
        return res;
    }

    /**
     * 管理员验证
     */
    @PostMapping("/admin/verify")
    public Map<String, Object> verifyAdmin(@RequestBody Map<String, String> data) {
        String username = data.get("username");
        String phone = data.get("phone");
        Map<String, Object> res = new HashMap<>();

        AdminUser admin = adminUserMapper.verify(username, phone);

        if (admin != null) {
            res.put("code", 200);
            res.put("msg", "管理员登录成功");
            res.put("username", admin.getUsername());
            res.put("role", "ADMIN");
        } else {
            res.put("code", 403);
            res.put("msg", "管理员验证失败");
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
        // 手机号校验
        String phoneRegex = "^1[3-9]\\d{9}$";
        if (user.getPhone() == null || !Pattern.matches(phoneRegex, user.getPhone())) {
            res.put("code", 400);
            res.put("msg", "手机号格式不正确");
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

    // --- 个人中心接口 (修复 Map.of 问题) ---

    // 获取个人信息
    @GetMapping("/user/profile")
    public Map<String, Object> getProfile(@RequestParam Long userId) {
        Map<String, Object> res = new HashMap<>();
        User user = userMapper.findById(userId);

        if (user != null) {
            user.setPassword(null); // 不返回密码
            res.put("code", 200);
            res.put("data", user);
        } else {
            res.put("code", 404);
            res.put("msg", "用户不存在");
        }
        return res;
    }

    // 更新个人信息
    @PostMapping("/user/update")
    public Map<String, Object> updateProfile(@RequestBody User user) {
        Map<String, Object> res = new HashMap<>();
        if(user.getId() == null) {
            res.put("code", 400);
            res.put("msg", "ID不能为空");
            return res;
        }

        userMapper.updateProfile(user);

        res.put("code", 200);
        res.put("msg", "更新成功");
        return res;
    }

    // 修改密码
    @PostMapping("/user/password")
    public Map<String, Object> updatePassword(@RequestBody Map<String, Object> data) {
        Map<String, Object> res = new HashMap<>();

        Long id = Long.valueOf(data.get("id").toString());
        String newPass = (String) data.get("password");

        userMapper.updatePassword(id, newPass);

        res.put("code", 200);
        res.put("msg", "密码修改成功");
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