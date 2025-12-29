package com.aplus.food.controller;

import com.aplus.food.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/recommend")
    public String recommend(@RequestBody Map<String, Object> params) {
        // 直接返回 Service 生成的 JSON 字符串
        return aiService.generate(params);
    }
}