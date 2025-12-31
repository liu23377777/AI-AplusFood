package com.aplus.food.mapper;

import com.aplus.food.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    User login(@Param("username") String username, @Param("password") String password);

    // 检查用户名
    int checkUsername(String username);

    // 新增：检查手机号
    @Select("SELECT count(*) FROM user WHERE phone = #{phone}")
    int checkPhone(String phone);

    // 新增：获取用户总数
    @Select("SELECT count(*) FROM user")
    int countUsers();

    // 新增：获取所有用户
    @Select("SELECT * FROM user ORDER BY id DESC")
    List<User> findAllUsers();

    // 新增：删除用户
    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteUser(Long id);

    int register(User user);

    @Update("UPDATE user SET username=#{username}, phone=#{phone}, preferences=#{preferences} WHERE id=#{id}")
    int updateProfile(User user);

    @Update("UPDATE user SET password=#{password} WHERE id=#{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);
}