package com.aplus.food.mapper;

import com.aplus.food.entity.Ingredient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface IngredientMapper {
    @Select("SELECT * FROM ingredient")
    List<Ingredient> findAll();
}