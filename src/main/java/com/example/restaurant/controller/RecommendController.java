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


@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecommendController {


    private final KakaoApiService kakaoApiService;
    private final RestaurantRepository restaurantRepository;


    /** 1. 기분 + 음식종류 기반 음식 추천 리스트 반환 */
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


    /** 2. 선택된 음식 기반으로 지역 맛집 검색 */
    @GetMapping("/restaurants")
    public ResponseEntity<List<Restaurant>> getRestaurantsByFood(
            @RequestParam String region,
            @RequestParam String food) {


        String keyword = region + " " + food + " 맛집";


// Kakao API 통해 맛집 검색 + 저장
        kakaoApiService.fetchAndSaveRestaurants(keyword);


// 저장된 DB에서 해당 지역+음식이 포함된 식당 목록 반환
        List<Restaurant> result = restaurantRepository.findByRegionContainingAndNameContaining(region, food);
        return ResponseEntity.ok(result);
    }
}