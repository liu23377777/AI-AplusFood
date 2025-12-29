package com.aplus.food.mapper;

import com.aplus.food.entity.Recipe;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface RecipeMapper {
    List<Recipe> findAll(Map<String, Object> params);

    // 新增：统计总数
    @Select("SELECT count(*) FROM recipe")
    int countRecipes();

    // 新增：删除
    @Delete("DELETE FROM recipe WHERE id = #{id}")
    int deleteById(Long id);

    // 新增：插入
    @Insert("INSERT INTO recipe(name, cuisine, tags, difficulty, duration, ingredients, steps, cover_img) " +
            "VALUES(#{name}, #{cuisine}, #{tags}, #{difficulty}, #{duration}, #{ingredients}, #{steps}, #{coverImg})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Recipe recipe);

    // 新增：更新
    @Update("UPDATE recipe SET name=#{name}, cuisine=#{cuisine}, difficulty=#{difficulty}, " +
            "duration=#{duration}, cover_img=#{coverImg} WHERE id=#{id}")
    int update(Recipe recipe);
}