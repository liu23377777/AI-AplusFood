package com.aplus.food.controller;

import com.aplus.food.mapper.RecipeMapper;
import com.aplus.food.mapper.SystemConfigMapper;
import com.aplus.food.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private UserMapper userMapper;
    @Autowired private RecipeMapper recipeMapper;
    @Autowired private SystemConfigMapper configMapper;

    // 获取统计数据
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> map = new HashMap<>();
        map.put("recipeCount", recipeMapper.countRecipes());
        map.put("userCount", userMapper.countUsers());
        // 这里的访问量和API调用如果是真实项目需要Redis，这里模拟一下动态增加
        map.put("visitCount", 1000 + (int)(Math.random() * 100));
        map.put("apiCount", 300 + (int)(Math.random() * 50));
        return map;
    }

    // 获取系统设置
    @GetMapping("/settings")
    public Map<String, String> getSettings() {
        Map<String, String> map = new HashMap<>();
        map.put("apiKey", configMapper.getValue("ai_api_key"));
        map.put("model", configMapper.getValue("ai_model"));
        return map;
    }

    // 更新系统设置
    @PostMapping("/settings")
    public Map<String, Object> updateSettings(@RequestBody Map<String, String> data) {
        configMapper.updateValue("ai_api_key", data.get("apiKey"));
        configMapper.updateValue("ai_model", data.get("model"));
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "配置已更新");
        return res;
    }
}