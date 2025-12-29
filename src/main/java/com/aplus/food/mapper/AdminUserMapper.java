package com.aplus.food.mapper;

import com.aplus.food.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminUserMapper {
    // 第一步：校验用户名和密码
    @Select("SELECT * FROM admin_user WHERE username = #{username} AND password = #{password}")
    AdminUser login(@Param("username") String username, @Param("password") String password);

    // 第二步：校验用户名和手机号
    @Select("SELECT * FROM admin_user WHERE username = #{username} AND phone = #{phone}")
    AdminUser verify(@Param("username") String username, @Param("phone") String phone);
}