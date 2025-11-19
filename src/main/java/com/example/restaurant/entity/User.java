package com.example.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password;

    private String region;              // 선호 지역
    private String pricePreference;     // 저렴 / 보통 / 비쌈

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> favoriteFoodCategories; // [한식, 양식, 중식 등]

    private String mood;                // 최근 선택한 기분
    private String lastFoodType;        // 최근 선택한 음식 카테고리
}
