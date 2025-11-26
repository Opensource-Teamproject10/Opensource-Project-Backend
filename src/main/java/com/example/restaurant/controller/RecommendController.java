package com.example.restaurant.controller;

import com.example.restaurant.dto.FoodRecommendationDto;
import com.example.restaurant.entity.Restaurant;
import com.example.restaurant.service.AIRecommendService;
import com.example.restaurant.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommend")
public class RecommendController {

    private final RecommendService recommendService;
    private final AIRecommendService aiRecommendService;

    /** ✅ 음식 추천 */
    @GetMapping("/foods")
    public ResponseEntity<List<FoodRecommendationDto>> recommendFoods(
            @RequestParam Long userId,
            @RequestParam String mood,
            @RequestParam String foodType
    ) {
        return ResponseEntity.ok(recommendService.recommendFoods(userId, mood, foodType));
    }

    /** ✅ 지역 + 음식 기반 맛집 추천 + 로그 저장 */
    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getRestaurantsByFood(
            @RequestParam Long userId,
            @RequestParam String region,
            @RequestParam String food) {
        return ResponseEntity.ok(recommendService.getRestaurantsByRegionAndFood(userId, region, food));
    }
}
