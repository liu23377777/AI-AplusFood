package com.aplus.food.entity;

import lombok.Data;

@Data
public class Recipe {
    private Long id;
    private String name;
    private String cuisine;     // 菜系
    private String tags;        // 标签 JSON 字符串
    private Integer difficulty; // 难度
    private Integer duration;   // 时间
    private String ingredients; // 食材 JSON 字符串
    private String steps;       // 步骤 JSON 字符串
    private String coverImg;    // 图片链接
}