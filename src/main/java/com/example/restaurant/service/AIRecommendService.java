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
     * ✅ AI 추천 (Map 그룹핑 + 캐시 적용)
     * 같은 userId + mood 조합이면 캐시에서 바로 반환됨.
     */
    @Cacheable(value = "recommendations", key = "#userId + '-' + #mood")
    public List<FoodRecommendationDto> getAIRecommendations(Long userId, String mood) {

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1️⃣ 동일한 기분(mood)으로 필터링된 모든 로그 조회
        List<UserFoodLog> logs = userFoodLogRepository.findByMood(mood);

        if (logs.isEmpty()) {
            System.out.println("⚠️ [AI추천] mood(" + mood + ") 로그 없음 → fallbackByMood() 호출");
            return fallbackByMood(mood);
        }

        // 2️⃣ 사용자별 음식 로그 그룹핑
        Map<Long, List<UserFoodLog>> logsByUser = logs.stream()
                .collect(Collectors.groupingBy(UserFoodLog::getUserId));

        // 3️⃣ 대상 사용자의 음식 집합
        Set<String> targetFoods = logsByUser.getOrDefault(userId, List.of())
                .stream().map(UserFoodLog::getFoodName).collect(Collectors.toSet());

        if (targetFoods.isEmpty()) {
            System.out.println("⚠️ 신규 유저 (id=" + userId + ") → mood별 인기 음식 fallback으로 대체");
            return fallbackByMood(mood);
        }
        // 4️⃣ 각 사용자와의 유사도 계산
        Map<Long, Double> similarityMap = new HashMap<>();
        for (Map.Entry<Long, List<UserFoodLog>> entry : logsByUser.entrySet()) {
            Long otherId = entry.getKey();
            if (otherId.equals(userId)) continue;

            Set<String> otherFoods = entry.getValue().stream()
                    .map(UserFoodLog::getFoodName).collect(Collectors.toSet());

            double similarity = cosineSimilarity(targetFoods, otherFoods);
            if (similarity > 0.0) {
                similarityMap.put(otherId, similarity);
            }
        }

        // 5️⃣ 유사도 상위 3명 선택
        List<Map.Entry<Long, Double>> topUsers = similarityMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(3)
                .toList();

        // 6️⃣ 가중치 기반 음식 점수 계산 (유사도 × 시간가중치)
        Map<String, Double> weightedScores = new HashMap<>();
        for (Map.Entry<Long, Double> entry : topUsers) {
            Long otherId = entry.getKey();
            double similarity = entry.getValue();

            List<UserFoodLog> userLogs = logsByUser.get(otherId);
            if (userLogs == null) continue;

            for (UserFoodLog log : userLogs) {
                long daysAgo = ChronoUnit.DAYS.between(log.getCreatedAt(), LocalDateTime.now());
                double timeWeight = Math.exp(-0.05 * daysAgo);  // 최근일수록 가중치↑
                double totalWeight = similarity * timeWeight;

                weightedScores.merge(log.getFoodName(), totalWeight, Double::sum);
            }
        }

        // 7️⃣ 상위 5개 음식 선택
        List<String> topFoods = weightedScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();

        // 8️⃣ DTO로 변환 (이미지 포함)
        List<FoodRecommendationDto> result = new ArrayList<>();
        for (String food : topFoods) {
            String imageUrl = kakaoApiService.fetchImageFromNaver(food);
            result.add(new FoodRecommendationDto(food, imageUrl));
        }

        return result;
    }

    /** ✅ Cosine Similarity */
    private double cosineSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        int intersection = 0;
        for (String food : a) {
            if (b.contains(food)) intersection++;
        }
        return intersection / (Math.sqrt(a.size()) * Math.sqrt(b.size()));
    }

    /** ✅ fallback: mood별 인기 음식 */
    private List<FoodRecommendationDto> fallbackByMood(String mood) {
        List<Object[]> rows = userFoodLogRepository.findPopularFoodsByMood(mood);
        return rows.stream()
                .limit(5)
                .map(r -> new FoodRecommendationDto(
                        (String) r[0],
                        kakaoApiService.fetchImageFromNaver((String) r[0])
                ))
                .collect(Collectors.toList());
    }
}
