package com.aplus.food.entity;

import lombok.Data;

@Data
public class VideoTutorial {
    private Long id;
    private String title;
    private String description;
    private String duration;
    private String coverImg;
    private String videoUrl;
    private String category;
    private Integer viewCount;
}
