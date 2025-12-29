package com.aplus.food.service.impl;

import com.aplus.food.mapper.SkillMapper;
import com.aplus.food.service.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SkillServiceImpl implements SkillService {

    @Autowired
    private SkillMapper skillMapper;

    @Override
    public Map<String, Object> getSkillPageData(String category) {
        Map<String, Object> data = new HashMap<>();
        data.put("skills", skillMapper.findSkills(category));
        data.put("videos", skillMapper.findVideosByCategory(category));
        return data;
    }
}
