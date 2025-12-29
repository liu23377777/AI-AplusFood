package com.aplus.food.service.impl;

import com.aplus.food.entity.Recipe;
import com.aplus.food.mapper.RecipeMapper;
import com.aplus.food.service.RecipeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecipeServiceImpl implements RecipeService {

    private static final Logger logger = LoggerFactory.getLogger(RecipeServiceImpl.class);
    private static final String DEFAULT_COVER_IMG = "https://placehold.co/300x200?text=Default+Image";

    @Autowired
    private RecipeMapper recipeMapper;

    @Override
    public List<Recipe> findAll(String cuisine, String difficultyStr, String timeRange, String keyword) {
        logger.info("开始查询菜谱列表: cuisine={}, difficultyStr={}, timeRange={}, keyword={}", 
                   cuisine, difficultyStr, timeRange, keyword);
        
        Map<String, Object> params = new HashMap<>();

        // 1. 菜系
        if (cuisine != null && !"全部菜系".equals(cuisine)) {
            params.put("cuisine", cuisine);
        }

        // 2. 搜索词
        if (keyword != null && !keyword.trim().isEmpty()) {
            params.put("keyword", keyword.trim());
        }

        // 3. 难度解析 ("⭐ (1星)" -> 1)
        if (difficultyStr != null && !"全部难度".equals(difficultyStr)) {
            if (difficultyStr.contains("1星")) params.put("difficulty", 1);
            else if (difficultyStr.contains("2星")) params.put("difficulty", 2);
            else if (difficultyStr.contains("3星")) params.put("difficulty", 3);
            else if (difficultyStr.contains("4星")) params.put("difficulty", 4);
            else if (difficultyStr.contains("5星")) params.put("difficulty", 5);
        }

        // 4. 时间解析 ("5-10分钟" -> min=5, max=10)
        if (timeRange != null && !"全部时间".equals(timeRange)) {
            if ("5分钟内".equals(timeRange)) {
                params.put("maxDuration", 5);
            } else if ("5-10分钟".equals(timeRange)) {
                params.put("minDuration", 5);
                params.put("maxDuration", 10);
            } else if ("10-20分钟".equals(timeRange)) {
                params.put("minDuration", 10);
                params.put("maxDuration", 20);
            } else if ("20-40分钟".equals(timeRange)) {
                params.put("minDuration", 20);
                params.put("maxDuration", 40);
            } else if ("40分钟以上".equals(timeRange)) {
                params.put("minDuration", 40);
            }
        }

        List<Recipe> recipes = recipeMapper.findAll(params);
        logger.info("查询到 {} 条菜谱记录", recipes.size());

        // 为没有封面图片的菜谱设置默认图片
        recipes.stream()
            .filter(recipe -> recipe.getCoverImg() == null || recipe.getCoverImg().isEmpty())
            .forEach(recipe -> recipe.setCoverImg(DEFAULT_COVER_IMG));
        
        return recipes;
    }
}