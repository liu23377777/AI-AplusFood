package com.aplus.food.entity;

import lombok.Data;

import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String phone;
    private Date createdAt;
    private String role; // ADMIN or USER
    private String preferences;
}