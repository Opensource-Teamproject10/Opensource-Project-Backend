package com.example.restaurant.service;

import com.example.restaurant.dto.FoodRecommendationDto;
import com.example.restaurant.entity.Restaurant;
import com.example.restaurant.entity.User;
import com.example.restaurant.entity.UserFoodLog;
import com.example.restaurant.repository.RestaurantRepository;
import com.example.restaurant.repository.UserFoodLogRepository;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class    RecommendService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserFoodLogRepository userFoodLogRepository;
    private final KakaoApiService kakaoApiService;
    private final AIRecommendService aiRecommendService;  // ✅ AI 추천 연동

    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    /**
     * ✅ 1. 음식 추천 (AI 추천 + DB 로그 없는 경우 기본 추천)
     */
    public List<FoodRecommendationDto> recommendFoods(Long userId, String mood, String foodType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setMood(mood);
        long totalLogCount = userFoodLogRepository.count();   // ✅ DB 전체 로그 수

        // 1️⃣ DB 전체 로그가 없는 경우 (시스템 초기 상태)
        if (totalLogCount == 0) {
            System.out.println("⚠️ [시스템 콜드스타트] DB 로그 없음 → 기본 추천으로 대체");
            return basicRecommend(mood, foodType);
        }

        return aiRecommendService.getAIRecommendations(userId, mood, foodType);
    }

    /**
     * ✅ 2. 지역 + 음식 기반 맛집 추천 (로그 기록 추가)
     */
    public List<Restaurant> getRestaurantsByRegionAndFood(Long userId, String region, String food) {
        String keyword = region + " " + food + " 맛집";
        System.out.println("🍽️ 검색 키워드: " + keyword);

        // ✅ 로그 기록 (비동기 저장)
        executor.submit(() -> {
            try {
                User user = userRepository.findById(userId).orElseThrow();

                String foodType = userFoodLogRepository.findFirstByFoodName(food)
                        .map(UserFoodLog::getFoodType)
                        .orElse("기타");
                UserFoodLog log = UserFoodLog.builder()
                        .userId(user.getId())
                        .mood(user.getMood())
                        .foodName(food)
                        .foodType(foodType)
                        .region(region)
                        .createdAt(LocalDateTime.now())
                        .build();
                userFoodLogRepository.save(log);
                System.out.println("🧾 [로그] 사용자 행동 기록: " + user.getName() + " - " + food);
            } catch (Exception e) {
                System.out.println("⚠️ 로그 기록 실패: " + e.getMessage());
            }
        });

        // ✅ DB 검색
        List<Restaurant> list = restaurantRepository.findByRegionContainingAndNameContaining(region, food);

        // ✅ 비어 있으면 비동기 수집
        if (list.isEmpty()) {
            executor.submit(() -> {
                try {
                    kakaoApiService.fetchAndSaveRestaurants(keyword);
                    System.out.println("🕓 데이터 없음 → Kakao 비동기 수집 시작: " + keyword);
                } catch (Exception ignored) {}
            });
            return List.of();
        }

        System.out.println("📦 [" + keyword + "] DB 로드: " + list.size() + "개");
        return list;
    }

    /**
     * ✅ 기본 추천 (DB 로그 없는 경우 fallback)
     */
    private List<FoodRecommendationDto> basicRecommend(String mood, String foodType) {
        List<String> foodNames = switch (foodType) {
            case "한식" -> mood.equals("행복") ? List.of("불고기", "비빔밥", "삼겹살")
                    : mood.equals("우울") ? List.of("순두부찌개", "된장찌개")
                    : mood.equals("스트레스") ? List.of("닭발", "떡볶이")
                    : List.of("김치찌개", "제육볶음");
            case "양식" -> List.of("스테이크", "피자", "파스타");
            case "중식" -> List.of("짜장면", "짬뽕", "탕수육");
            case "일식" -> List.of("초밥", "돈카츠", "우동");
            default -> List.of("치킨", "햄버거", "샌드위치");
        };

        List<FoodRecommendationDto> result = new ArrayList<>();
        for (String food : foodNames) {
            String imageUrl = kakaoApiService.fetchImageFromNaver(food);
            result.add(new FoodRecommendationDto(food, imageUrl,foodType));
        }

        return result;
    }
}
