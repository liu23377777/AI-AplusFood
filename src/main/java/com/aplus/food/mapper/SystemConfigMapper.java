package com.aplus.food.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface SystemConfigMapper {
    @Select("SELECT config_value FROM system_config WHERE config_key = #{key}")
    String getValue(String key);

    @Update("UPDATE system_config SET config_value = #{value} WHERE config_key = #{key}")
    int updateValue(@Param("key") String key, @Param("value") String value);
}