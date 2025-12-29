package com.aplus.food.service;
import com.aplus.food.entity.Ingredient;
import java.util.List;

public interface IngredientService {
    List<Ingredient> findAll();
}