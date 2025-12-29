package com.aplus.food.service.impl;

import com.aplus.food.mapper.SeasonalConfigMapper;
import com.aplus.food.service.SeasonalConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SeasonalConfigServiceImpl implements SeasonalConfigService {

    @Autowired
    private SeasonalConfigMapper seasonalConfigMapper;

    @Override
    public List<Map<String, Object>> getAllSeasonalConfigs() {
        return seasonalConfigMapper.getSeasonalDetails();
    }
}