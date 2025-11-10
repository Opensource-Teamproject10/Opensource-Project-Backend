package com.example.restaurant.service;

import com.example.restaurant.dto.FoodRecommendationDto;
import com.example.restaurant.entity.UserFoodLog;
import com.example.restaurant.repository.UserFoodLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIRecommendService {

    private final UserFoodLogRepository userFoodLogRepository;
    private final KakaoApiService kakaoApiService;

    /**
     * ✅ AI 추천 (Map 그룹핑 + 캐시 적용)
     * 같은 userId + mood 조합이면 캐시에서 바로 반환됨.
     */
    @Cacheable(value = "recommendations", key = "#userId + '-' + #mood")
    public List<FoodRecommendationDto> getAIRecommendations(Long userId, String mood) {

        // 1️⃣ DB에서 로그 전부 가져오기
        List<UserFoodLog> logs = userFoodLogRepository.findAll();
        if (logs.isEmpty()) return List.of();

        // 2️⃣ 유저별 음식 로그를 Map으로 그룹핑 (빠른 접근)
        Map<Long, Set<String>> userFoodMap = logs.stream()
                .collect(Collectors.groupingBy(
                        UserFoodLog::getUserId,
                        Collectors.mapping(UserFoodLog::getFoodName, Collectors.toSet())
                ));

        // 3️⃣ 타깃 유저 음식 목록
        Set<String> targetFoods = userFoodMap.getOrDefault(userId, Set.of());
        if (targetFoods.isEmpty()) {
            return fallbackByMood(mood);
        }

        // 4️⃣ 각 유저와의 유사도 계산 (Cosine)
        Map<Long, Double> similarityMap = new HashMap<>();
        for (Map.Entry<Long, Set<String>> entry : userFoodMap.entrySet()) {
            Long otherUser = entry.getKey();
            if (otherUser.equals(userId)) continue;
            double similarity = cosineSimilarity(targetFoods, entry.getValue());
            similarityMap.put(otherUser, similarity);
        }

        // 5️⃣ 상위 3명의 유사 유저 추출
        List<Long> similarUsers = similarityMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        // 6️⃣ 로그를 userId 기준으로 미리 그룹핑
        Map<Long, List<UserFoodLog>> logsByUser = logs.stream()
                .collect(Collectors.groupingBy(UserFoodLog::getUserId));

        // 7️⃣ 유사 유저의 동일 mood 음식만 모으기 (Map 그룹 접근)
        List<String> candidateFoods = similarUsers.stream()
                .flatMap(u -> logsByUser.getOrDefault(u, List.of()).stream())
                .filter(l -> mood.equals(l.getMood()))
                .map(UserFoodLog::getFoodName)
                .toList();

        if (candidateFoods.isEmpty()) {
            return fallbackByMood(mood);
        }

        // 8️⃣ 음식 등장 빈도 계산 후 상위 5개 선정
        Map<String, Long> frequency = candidateFoods.stream()
                .collect(Collectors.groupingBy(f -> f, Collectors.counting()));

        List<String> topFoods = frequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();

        // 9️⃣ Kakao/Naver 이미지 매핑
        List<FoodRecommendationDto> result = new ArrayList<>();
        for (String food : topFoods) {
            String imageUrl = kakaoApiService.fetchImageFromNaver(food);
            result.add(new FoodRecommendationDto(food, imageUrl));
        }

        System.out.println("🧠 [AI 추천] userId=" + userId + " mood=" + mood + " → " + result.size() + "개 결과 반환");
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
