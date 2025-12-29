package com.aplus.food.service;

import com.aplus.food.entity.User;

public interface UserService {
    User login(String username, String password);
    boolean register(User user);
}