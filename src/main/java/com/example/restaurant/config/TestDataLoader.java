package com.example.restaurant.config;

import com.example.restaurant.entity.User;
import com.example.restaurant.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class TestDataLoader {

    private final UserRepository userRepository;

    private static final List<String> MOODS = List.of("행복", "우울","스트레스", "피곤","활기","로맨틱","편안","신남");
    private static final List<String> FOOD_POOL = List.of(
            "불고기", "비빔밥", "삼겹살", "김치찌개", "된장찌개",
            "순두부찌개", "닭발", "떡볶이", "초밥", "돈카츠",
            "우동", "라멘", "짜장면", "짬뽕", "탕수육",
            "치킨", "피자", "햄버거", "파스타", "스테이크",
            "샐러드", "샌드위치", "김밥", "제육볶음", "순대국"
    );
    private static final List<String> REGIONS = List.of("서울", "부산", "대구", "인천", "광주", "대전", "울산");
    private static final List<String> PRICE_PREF = List.of("저렴", "보통", "비쌈");

    @PostConstruct
    public void init() {
        if (userRepository.count() > 0) return; // 이미 데이터 있다면 생성 안 함

        Random random = new Random();
        List<User> users = new ArrayList<>();

        // ✅ 200명 유저 생성
        for (int i = 1; i <= 200; i++) {
            User user = new User();
            user.setName("user" + i);
            user.setEmail("user" + i + "@example.com");
            user.setPassword("pass" + i);
            user.setRegion(REGIONS.get(random.nextInt(REGIONS.size())));
            user.setPricePreference(PRICE_PREF.get(random.nextInt(PRICE_PREF.size())));
            user.setFavoriteFoodCategories(pickRandomSubset(FOOD_POOL, 3, random));
            user.setMood(MOODS.get(random.nextInt(MOODS.size())));
            user.setLastFoodType(FOOD_POOL.get(random.nextInt(FOOD_POOL.size())));

            users.add(user);
        }

        userRepository.saveAll(users);

        System.out.println("✅ 테스트 데이터 삽입 완료: " + users.size() + "명 생성됨 (음식 로그 없음)");
    }

    /** 랜덤 부분집합 선택 */
    private List<String> pickRandomSubset(List<String> list, int count, Random random) {
        List<String> copy = new ArrayList<>(list);
        Collections.shuffle(copy, random);
        return copy.subList(0, count);
    }
}
