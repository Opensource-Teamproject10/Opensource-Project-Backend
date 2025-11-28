package com.example.restaurant.config;

import com.example.restaurant.entity.UserFoodLog;
import com.example.restaurant.repository.UserFoodLogRepository;
import com.example.restaurant.repository.UserRepository;
import com.example.restaurant.service.FoodLogGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
@Profile("!test")
public class LogAutoSeedRunner {

    private final FoodLogGeneratorService generatorService;
    private final UserFoodLogRepository foodLogRepository;
    private final UserRepository userRepository;   // ⭐ 추가

    @Bean

    public ApplicationRunner autoSeedLogs() {
        return args -> {

            long count = foodLogRepository.count();

            if (count >= 1000) {
                log.info("🍀 기존 로그 {}건 존재 → 자동생성 스킵", count);
                return;
            }

            // 1) JSON 파일 읽기
            String json = Files.readString(Path.of("food_logs.json"));

            // 2) JSON → 객체
            List<UserFoodLog> logs = generatorService.parseJson(json);

            // 3) ⭐ userId 유효성 검사 (존재하는 사용자만 저장)
            List<UserFoodLog> validLogs = logs.stream()
                    .filter(log -> userRepository.existsById(log.getUserId()))
                    .toList();

            int removedCount = logs.size() - validLogs.size();

            if (removedCount > 0) {
                log.warn("⚠️ userId가 존재하지 않는 로그 {}건 필터링됨", removedCount);
            }

            // 4) DB 저장
            foodLogRepository.saveAll(validLogs);

            log.info("✅ {}개 로그 저장 완료! (총 {} 중 유효 {})",
                    validLogs.size(), logs.size(), logs.size() - removedCount);
        };
    }
}
