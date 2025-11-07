package com.example.restaurant.controller;

import com.example.restaurant.dto.FoodRecommendationDto;
import com.example.restaurant.entity.Restaurant;
import com.example.restaurant.repository.RestaurantRepository;
import com.example.restaurant.service.KakaoApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecommendController {

    private final KakaoApiService kakaoApiService;
    private final RestaurantRepository restaurantRepository;

    // 단일 스레드 풀 — 중복 insert 방지
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** ✅ 1. 기분 + 음식종류 기반 음식 추천 리스트 반환 */
    @GetMapping("/foods")
    public ResponseEntity<List<FoodRecommendationDto>> recommendFoods(
            @RequestParam String mood,
            @RequestParam String foodType) {

        List<String> foodNames = new ArrayList<>();

        if (foodType.equals("한식")) {
            if (mood.equals("행복")) foodNames = List.of("불고기", "김치찌개", "삼겹살");
            else if (mood.equals("우울")) foodNames = List.of("제육볶음", "순두부찌개", "된장찌개");
            else foodNames = List.of("비빔밥", "칼국수");
        } else if (foodType.equals("양식")) {
            foodNames = List.of("피자", "스테이크", "파스타");
        } else if (foodType.equals("중식")) {
            foodNames = List.of("짜장면", "마라탕", "탕수육");
        } else {
            foodNames = List.of("치킨", "햄버거", "돈까스");
        }

        List<FoodRecommendationDto> result = new ArrayList<>();
        for (String food : foodNames) {
            String imageUrl = kakaoApiService.fetchImageFromNaver(food);
            result.add(new FoodRecommendationDto(food, imageUrl));
        }

        return ResponseEntity.ok(result);
    }

    /** ✅ 2. 지역 + 음식 기반 맛집 추천 (비동기 수집 구조 적용) */
    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getRestaurantsByFood(
            @RequestParam String region,
            @RequestParam String food) {

        String keyword = region + " " + food + " 맛집";
        System.out.println("🍽️ 검색 키워드: " + keyword);

        // 1️⃣ DB에서 먼저 검색
        List<Restaurant> list = restaurantRepository.findByRegionContainingAndNameContaining(region, food);

        // 2️⃣ DB가 비어있으면 Kakao API 비동기 수집
        if (list.isEmpty()) {
            executor.submit(() -> {
                try {
                    kakaoApiService.fetchAndSaveRestaurants(keyword);
                    System.out.println("🕓 데이터 없음 → 비동기 수집 시작: " + keyword);
                } catch (Exception ignored) {}
            });

            // ⚠️ 프론트는 빈 리스트를 받으면 “로딩 중” UI 표시 가능
            return ResponseEntity.ok(List.of());
        }

        // 3️⃣ DB에 데이터가 있으면 바로 반환
        System.out.println("📦 [" + keyword + "] DB 로드: " + list.size() + "개");
        return ResponseEntity.ok(list);
    }
}
