package com.aplus.food.service.impl;

import com.aplus.food.entity.User;
import com.aplus.food.mapper.UserMapper;
import com.aplus.food.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(String username, String password) {
        return userMapper.login(username, password);
    }

    @Override
    public boolean register(User user) {
        // 1. 检查用户名
        if (userMapper.checkUsername(user.getUsername()) > 0) {
            throw new RuntimeException("用户名已存在"); // 抛出异常由 Controller 捕获
        }
        // 2. 【新增】检查手机号
        if (userMapper.checkPhone(user.getPhone()) > 0) {
            throw new RuntimeException("手机号已注册，请检查您的手机号输入是否正确");
        }
        return userMapper.register(user) > 0;
    }
}