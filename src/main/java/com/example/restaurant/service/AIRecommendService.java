package com.example.restaurant.service;

import com.example.restaurant.dto.FoodRecommendationDto;
import com.example.restaurant.entity.User;
import com.example.restaurant.entity.UserFoodLog;
import com.example.restaurant.repository.UserFoodLogRepository;
import com.example.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIRecommendService {

    private final UserFoodLogRepository userFoodLogRepository;
    private final KakaoApiService kakaoApiService;
    private final UserRepository userRepository;

    /**
     * AI 추천 (mood + 지금 먹고 싶은 wantCategory 기반)
     */
    @Cacheable(value = "recommendations", key = "#userId + '-' + #mood + '-' + #wantCategory")
    public List<FoodRecommendationDto> getAIRecommendations(Long userId,
                                                            String mood,
                                                            String wantCategory) {

        // 대상 사용자 로딩
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1) mood에 해당하는 모든 로그 조회
        List<UserFoodLog> moodLogs = userFoodLogRepository.findByMood(mood);
        if (moodLogs.isEmpty()) {
            return fallbackByMood(mood);
        }

        // 2) 사용자별 로그 그룹핑
        Map<Long, List<UserFoodLog>> logsByUser = moodLogs.stream()
                .collect(Collectors.groupingBy(UserFoodLog::getUserId));

        // 3) 대상 유저가 mood일 때 먹은 음식
        Set<String> targetFoods = logsByUser.getOrDefault(userId, List.of())
                .stream().map(UserFoodLog::getFoodName).collect(Collectors.toSet());

        if (targetFoods.isEmpty()) {
            return fallbackByMood(mood);
        }

        // 4) 전체 사용자 목록 로딩
        List<User> allUsers = userRepository.findAll();

        // 5) 프로필 + 음식기반 유사도 계산
        Map<Long, Double> similarityMap = new HashMap<>();

        for (User other : allUsers) {
            if (other.getId().equals(userId)) continue;

            double profileSim = userProfileSimilarity(targetUser, other);

            Set<String> otherFoods = logsByUser.getOrDefault(other.getId(), List.of())
                    .stream().map(UserFoodLog::getFoodName).collect(Collectors.toSet());

            double foodSim = cosineSimilarity(targetFoods, otherFoods);

            double finalSim = (0.5 * profileSim) + (0.5 * foodSim);

            if (finalSim > 0) similarityMap.put(other.getId(), finalSim);
        }

        // 6) 유사 사용자 top 10 추출
        List<Long> topUsers = similarityMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .toList();

        // 7) 음식 점수 계산 (유사도 × 시간 × wantCategory)
        Map<String, Double> weightedScores = new HashMap<>();

        for (Long otherId : topUsers) {
            for (UserFoodLog log : logsByUser.getOrDefault(otherId, List.of())) {

                if (!log.getMood().equals(mood)) continue;

                long daysAgo = ChronoUnit.DAYS.between(log.getCreatedAt(), LocalDateTime.now());
                double timeWeight = Math.exp(-0.05 * daysAgo);

                double simWeight = similarityMap.get(otherId);

                // 🔥 wantCategory 기반 가중치 (단일)
                double categoryWeight = log.getFoodType().equals(wantCategory) ? 1.4 : 1.0;

                double score = simWeight * timeWeight * categoryWeight;

                weightedScores.merge(log.getFoodName(), score, Double::sum);
            }
        }

        // 8) 상위 음식 30개 선정
        List<String> topFoods = weightedScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(30)
                .map(Map.Entry::getKey)
                .toList();

        if (topFoods.isEmpty()) {
            System.out.println("⚠️ wantCategory에 해당하는 추천 없음 → fallbackByCategory 실행");
            return fallbackByCategory(wantCategory);
        }

        // 9) DTO 변환
        List<FoodRecommendationDto> result = new ArrayList<>();
        for (String food : topFoods) {
            String foodType = findFoodTypeByName(food);
            String imageUrl = kakaoApiService.fetchImageFromNaver(food);

            result.add(new FoodRecommendationDto(
                    food,
                    imageUrl,
                    foodType
            ));
        }

        return result;
    }

    /**
     * 프로필 기반 유사도
     */
    private double userProfileSimilarity(User a, User b) {
        double score = 0.0;

        if (Objects.equals(a.getPreferredArea(), b.getPreferredArea()))
            score += 0.4;

        if (Objects.equals(a.getPriceRange(), b.getPriceRange()))
            score += 0.3;

        // foodCategories = "한식,중식,양식"
        Set<String> setA = parseCategories(a.getFoodCategories());
        Set<String> setB = parseCategories(b.getFoodCategories());

        if (!setA.isEmpty() && !setB.isEmpty()) {
            int inter = 0;
            for (String s : setA) if (setB.contains(s)) inter++;

            score += (0.3 * inter) / Math.sqrt(setA.size() * setB.size());
        }

        return score;
    }

    private Set<String> parseCategories(String categories) {
        if (categories == null || categories.isBlank()) return Set.of();
        String[] arr = categories.split(",");
        return new HashSet<>(Arrays.asList(arr));
    }


    /**
     * 음식 기반 유사도
     */
    private double cosineSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;

        int inter = 0;
        for (String food : a) if (b.contains(food)) inter++;

        return inter / (Math.sqrt(a.size()) * Math.sqrt(b.size()));
    }

    /**
     * fallback 추천
     */
    private List<FoodRecommendationDto> fallbackByMood(String mood) {
        List<Object[]> rows = userFoodLogRepository.findPopularFoodsByMood(mood);

        return rows.stream()
                .limit(5)
                .map(r -> {
                    String foodName = (String) r[0];
                    String foodType = findFoodTypeByName(foodName);
                    String image = kakaoApiService.fetchImageFromNaver(foodName);

                    return new FoodRecommendationDto(foodName, image, foodType);
                })
                .collect(Collectors.toList());
    }

    /**
     * foodName으로 foodType 찾기
     */
    private String findFoodTypeByName(String foodName) {
        return userFoodLogRepository.findFirstByFoodName(foodName)
                .map(UserFoodLog::getFoodType)
                .orElse("기타");
    }

    private List<FoodRecommendationDto> fallbackByCategory(String category) {

        List<Object[]> rows = userFoodLogRepository.findPopularFoodsByFoodType(category);

        return rows.stream()
                .limit(30)
                .map(r -> {
                    String foodName = (String) r[0];
                    String foodType = category;
                    String img = kakaoApiService.fetchImageFromNaver(foodName);

                    return new FoodRecommendationDto(foodName, img, foodType);
                })
                .collect(Collectors.toList());
    }

}
