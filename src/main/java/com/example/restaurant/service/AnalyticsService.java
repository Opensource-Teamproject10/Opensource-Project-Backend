package com.example.restaurant.service;

import com.example.restaurant.dto.PopularFoodDto;
import com.example.restaurant.repository.UserFoodLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserFoodLogRepository userFoodLogRepository;

    /** ✅ 특정 기분(mood)에 따라 인기 음식 TOP5 반환 */
    public List<PopularFoodDto> getPopularFoodsByMood(String mood) {
        List<Object[]> rows = userFoodLogRepository.findPopularFoodsByMood(mood);

        List<PopularFoodDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            String foodName = (String) row[0];
            Long count = (Long) row[1];
            result.add(new PopularFoodDto(foodName, count));
        }

        // 상위 5개만 반환
        return result.size() > 5 ? result.subList(0, 5) : result;
    }
}
