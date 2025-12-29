package com.aplus.food.entity;

import lombok.Data;

@Data
public class SeasonalConfig {
    private Long id;
    private String seasonName;
    private String ingredientName; // 修改这里：直接存名字
    private String description;
    private Integer displayOrder;
}