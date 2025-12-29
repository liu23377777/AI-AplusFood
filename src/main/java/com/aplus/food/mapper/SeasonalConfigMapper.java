package com.aplus.food.mapper;

import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface SeasonalConfigMapper {
    // 返回 Map 而不是 DTO
    List<Map<String, Object>> getSeasonalDetails();
}