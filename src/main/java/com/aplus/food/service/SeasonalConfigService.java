package com.aplus.food.service;

import java.util.List;
import java.util.Map;

public interface SeasonalConfigService {
    // 获取原始数据列表
    List<Map<String, Object>> getAllSeasonalConfigs();
}