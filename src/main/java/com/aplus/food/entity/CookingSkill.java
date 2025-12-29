package com.aplus.food.entity;
import lombok.Data;

@Data
public class CookingSkill {
    private Long id;
    private String title;
    private String category;
    private String summary;
    private Integer readTime;
    private String icon;
}