package com.aplus.food.entity;

import lombok.Data;

@Data
public class Ingredient {
    private Long id;
    private String name;
    private String pairings; // 存 JSON 字符串
    private String nutrition; // 存 JSON 字符串
}