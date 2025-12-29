package com.aplus.food.service;

import com.aplus.food.entity.Recipe;
import java.util.List;

public interface RecipeService {
    List<Recipe> findAll(String cuisine, String difficultyStr, String timeRange, String keyword);
}