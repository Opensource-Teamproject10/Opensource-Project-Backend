package com.example.restaurant.controller;

import com.example.restaurant.dto.PopularFoodDto;
import com.example.restaurant.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /** ✅ mood별 인기 음식 TOP5 조회 */
    @GetMapping("/popular")
    public ResponseEntity<List<PopularFoodDto>> getPopularFoods(@RequestParam String mood) {
        List<PopularFoodDto> result = analyticsService.getPopularFoodsByMood(mood);
        return ResponseEntity.ok(result);
    }
}
