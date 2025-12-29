package com.aplus.food.mapper;

import com.aplus.food.entity.CookingSkill;
import com.aplus.food.entity.VideoTutorial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SkillMapper {

    // 技巧列表（分类）
    List<CookingSkill> findSkills(@Param("category") String category);
    List<VideoTutorial> findVideosByCategory(@Param("category") String category);
}
