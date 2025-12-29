package com.aplus.food.controller;

import com.aplus.food.entity.Recipe;
import com.aplus.food.mapper.RecipeMapper;
import com.aplus.food.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RecipeMapper recipeMapper;

    // 查询列表 (保留原有逻辑)
    @GetMapping
    public List<Recipe> list(
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String time,
            @RequestParam(required = false) String keyword
    ) {
        return recipeService.findAll(cuisine, difficulty, time, keyword);
    }

    // --- 管理员使用的接口 ---

    // 新增菜谱
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Recipe recipe) {
        recipeMapper.insert(recipe);

        // 修改点：使用 HashMap 替代 Map.of
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "添加成功");
        return res;
    }

    // 更新菜谱
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Recipe recipe) {
        recipeMapper.update(recipe);

        // 修改点：使用 HashMap 替代 Map.of
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "更新成功");
        return res;
    }

    // 删除菜谱
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        recipeMapper.deleteById(id);

        // 修改点：使用 HashMap 替代 Map.of
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "删除成功");
        return res;
    }
}