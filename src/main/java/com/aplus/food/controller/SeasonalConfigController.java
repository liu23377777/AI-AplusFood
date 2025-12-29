package com.aplus.food.controller;

import com.aplus.food.service.SeasonalConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seasonal")
@CrossOrigin
public class SeasonalConfigController {

    @Autowired
    private SeasonalConfigService seasonalConfigService;

    @GetMapping
    public List<Map<String, Object>> list() {
        return seasonalConfigService.getAllSeasonalConfigs();
    }
}