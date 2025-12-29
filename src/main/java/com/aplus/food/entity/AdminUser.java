package com.aplus.food.entity;
import lombok.Data;

@Data
public class AdminUser {
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String role;
}