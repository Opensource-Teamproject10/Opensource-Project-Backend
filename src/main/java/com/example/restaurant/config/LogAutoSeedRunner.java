package com.example.restaurant.config;

import com.example.restaurant.entity.UserFoodLog;
import com.example.restaurant.repository.UserFoodLogRepository;
import com.example.restaurant.service.FoodLogGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class LogAutoSeedRunner {

    private final FoodLogGeneratorService generatorService;
    private final UserFoodLogRepository foodLogRepository;

    @Bean
    public ApplicationRunner autoSeedLogs() {
        return args -> {

            long count = foodLogRepository.count();

            if (count >= 1000) {
                log.info("🍀 기존 로그 {}건 존재 → 자동생성 스킵", count);
                return;
            }

            log.info("🚀 서버 시작 → Gemma3 LLM으로 초기 음식 로그 생성 중...");

            String json = generatorService.generateFoodLogs(1000);
            List<UserFoodLog> logs = generatorService.parseJson(json);

            foodLogRepository.saveAll(logs);

            log.info("✅ 초기 로그 {}건 저장 완료", logs.size());
        };
    }
}
