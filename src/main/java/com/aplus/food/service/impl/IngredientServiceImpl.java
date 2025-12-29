package com.aplus.food.service.impl;

import com.aplus.food.entity.Ingredient;
import com.aplus.food.mapper.IngredientMapper;
import com.aplus.food.service.IngredientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IngredientServiceImpl implements IngredientService {
    @Autowired
    private IngredientMapper ingredientMapper;

    @Override
    public List<Ingredient> findAll() {
        return ingredientMapper.findAll();
    }
}