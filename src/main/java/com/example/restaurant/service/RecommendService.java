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

@Service
@RequiredArgsConstructor
public class RecommendService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserFoodLogRepository userFoodLogRepository;
    private final GooglePlacesService googlePlacesService;   // ⭐ Kakao → Google로 변경
    private final AIRecommendService aiRecommendService;


    /**
     * 1️⃣ 음식 추천 (AI 기반)
     */
    public List<FoodRecommendationDto> recommendFoods(Long userId, String mood, String foodType) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setMood(mood);
        long totalLogCount = userFoodLogRepository.count();

        // 콜드스타트 → 기본 추천 제공
        if (totalLogCount == 0) {
            return basicRecommend(mood, foodType);
        }

        return aiRecommendService.getAIRecommendations(userId, mood, foodType);
    }


    /**
     * 2️⃣ 지역 + 음식 기반 맛집 추천 (Google Places 기반)
     *    - DB에서 먼저 찾고
     *    - 없으면 즉시 Google에서 가져온 뒤 반환
     */
    public List<Restaurant> getRestaurantsByRegionAndFood(Long userId,
                                                          String region,
                                                          String food) {

        String keyword = region + " " + food + " 맛집";
        System.out.println("🍽 검색 키워드: " + keyword);

        // ⭐ 유저 행동 로그는 비동기 저장 유지 (지연돼도 상관 없음)
        saveUserFoodLog(userId, region, food);


        // 1) DB 우선 조회
        List<Restaurant> list =
                restaurantRepository.findByRegionContainingAndNameContaining(region, food);

        if (!list.isEmpty()) {
            System.out.println("📦 DB 로드 성공: " + list.size() + "개");
            return list;
        }

        // 2) DB 없으면 → Google Places 즉시 호출해서 가져오기
        System.out.println("🔍 DB 없음 → Google Places 호출 시작");

        List<Restaurant> fetched = googlePlacesService.fetchAndReturnRestaurants(keyword);

        if (fetched.isEmpty()) {
            System.out.println("❌ Google Places에서도 결과 없음");
            return List.of();
        }

        System.out.println("🍱 Google Places에서 새로운 맛집 " + fetched.size() + "개 반환");

        return fetched;
    }


    /**
     * 3️⃣ 유저 행동 로그 저장 (비동기 삭제 → 즉시 저장)
     *    → 추천 품질에 중요함
     */
    private void saveUserFoodLog(Long userId, String region, String food) {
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
            System.out.println("🧾 유저 로그 저장: " + food);

        } catch (Exception e) {
            System.out.println("⚠️ 로그 저장 실패: " + e.getMessage());
        }
    }


    /**
     * 4️⃣ 기본 메뉴 추천 (콜드스타트 시)
     */
    private List<FoodRecommendationDto> basicRecommend(String mood, String foodType) {

        List<String> foodNames = switch (foodType) {
            case "한식" -> mood.equals("행복") ? List.of("불고기", "비빔밥", "삼겹살")
                    : mood.equals("우울") ? List.of("순두부찌개", "된장찌개")
                    : mood.equals("스트레스") ? List.of("닭발", "떡볶이")
                    : List.of("김치찌개", "제육볶음");
            case "양식" -> List.of("스테이크", "피자", "파스타", "모닝빵", "피자빵"
            , "리조또", "스프", "키나페", "버팔로윙");
            case "중식" -> List.of("짜장면", "짬뽕", "탕수육");
            case "일식" -> List.of("초밥", "돈카츠", "우동");
            default -> List.of("치킨", "햄버거", "샌드위치");
        };

        List<FoodRecommendationDto> result = new ArrayList<>();
        for (String food : foodNames) {
            result.add(new FoodRecommendationDto(food, "", foodType));  // ⭐ 이미지는 기본 빈값
        }

        return result;
    }
}
