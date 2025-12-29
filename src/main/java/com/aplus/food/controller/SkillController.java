package com.aplus.food.controller;

import com.aplus.food.service.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/skills")
@CrossOrigin
public class SkillController {

    @Autowired
    private SkillService skillService;

    @GetMapping
    public Map<String, Object> index(
            @RequestParam(defaultValue = "全部技巧") String category) {
        return skillService.getSkillPageData(category);
    }
}
