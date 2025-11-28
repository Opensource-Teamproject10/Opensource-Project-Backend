package com.example.restaurant.controller;

import com.example.restaurant.dto.FoodRecommendationDto;
import com.example.restaurant.entity.Restaurant;
import com.example.restaurant.service.AIRecommendService;
import com.example.restaurant.service.RecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

    /**
     * 🥘 AI 기반 음식 추천 API
     */
    @Operation(
            summary = "AI 음식 추천",
            description = "사용자의 기분(mood)과 선호 음식 카테고리(foodType)를 기반으로 맞춤형 음식 추천 리스트를 반환합니다."
    )
    @GetMapping("/foods")
    public ResponseEntity<List<FoodRecommendationDto>> recommendFoods(
            @Parameter(description = "사용자 ID") @RequestParam Long userId,
            @Parameter(description = "사용자의 현재 기분 (행복/우울/스트레스 등)") @RequestParam String mood,
            @Parameter(description = "추천 받고 싶은 음식 카테고리 (한식/일식/중식 등)") @RequestParam String foodType
    ) {
        return ResponseEntity.ok(recommendService.recommendFoods(userId, mood, foodType));
    }

    /**
     * 🍽️ 지역 + 음식 키워드 기반 맛집 검색 API
     */
    @Operation(
            summary = "지역 기반 맛집 조회",
            description = "지역 + 음식명 조합으로 맛집을 검색하고, 사용자 행동을 로그로 기록합니다."
    )
    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getRestaurantsByFood(
            @Parameter(description = "사용자 ID") @RequestParam Long userId,
            @Parameter(description = "검색할 지역 (예: 서울, 부산)") @RequestParam String region,
            @Parameter(description = "검색할 음식명 (예: 삼겹살, 초밥)") @RequestParam String food
    ) {
        return ResponseEntity.ok(recommendService.getRestaurantsByRegionAndFood(userId, region, food));
    }
}
